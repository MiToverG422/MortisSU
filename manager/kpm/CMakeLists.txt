cmake_minimum_required(VERSION 3.22.1)
project(MortisKpm VERSION 0.1.2 LANGUAGES C)

if(PROJECT_VERSION_MAJOR GREATER 255 OR PROJECT_VERSION_MINOR GREATER 255 OR PROJECT_VERSION_PATCH GREATER 255)
    message(FATAL_ERROR "MortisSU KPM version components must fit in one byte")
endif()
math(EXPR mortis_release "(${PROJECT_VERSION_MAJOR} << 16) | (${PROJECT_VERSION_MINOR} << 8) | ${PROJECT_VERSION_PATCH}")

set(upstream "${CMAKE_CURRENT_SOURCE_DIR}/upstream")
set(native_dir "${KPM_JNI_DIR}/${ANDROID_ABI}")
set(asset_dir "${KPM_ASSET_DIR}/kpatch-next")
file(MAKE_DIRECTORY "${native_dir}" "${asset_dir}")
configure_file("${upstream}/LICENSE" "${asset_dir}/LICENSE" COPYONLY)
configure_file(SOURCE.txt "${asset_dir}/SOURCE.txt" COPYONLY)
file(CONFIGURE OUTPUT "${asset_dir}/VERSION" CONTENT "${PROJECT_VERSION}\n")
configure_file("${upstream}/kernel/include/preset.h" preset.h COPYONLY)

add_executable(kptools
    upstream/tools/image.c upstream/tools/kallsym.c upstream/tools/kptools.c
    upstream/tools/order.c upstream/tools/insn.c upstream/tools/patch.c
    upstream/tools/symbol.c upstream/tools/kpm.c upstream/tools/common.c
    upstream/tools/sha256.c
)
target_include_directories(kptools PRIVATE "${CMAKE_CURRENT_BINARY_DIR}")
target_link_libraries(kptools PRIVATE z)
set_target_properties(kptools PROPERTIES OUTPUT_NAME libmortis_kptools SUFFIX .so RUNTIME_OUTPUT_DIRECTORY "${native_dir}")

add_executable(kpatch
    upstream/user/main.c upstream/user/kpatch.c upstream/user/kpm.c
    upstream/user/kpextension.c upstream/user/rehook.c
)
target_include_directories(kpatch PRIVATE "${upstream}/kernel/patch/include" "${CMAKE_CURRENT_SOURCE_DIR}")
target_compile_definitions(kpatch PRIVATE ANDROID MORTISSU_KPM_RELEASE=${mortis_release})
set_target_properties(kpatch PROPERTIES OUTPUT_NAME libmortis_kpatch SUFFIX .so RUNTIME_OUTPUT_DIRECTORY "${native_dir}")

# The boot payload is freestanding AArch64. The Android toolchain is used only
# for the two Android executables above.
# Reserve x18 in the payload to preserve Android's kernel shadow call stack.
set(kernel "${upstream}/kernel")
set(payload_build "${CMAKE_CURRENT_BINARY_DIR}/payload")
get_filename_component(llvm_bin "${CMAKE_C_COMPILER}" DIRECTORY)
if(CMAKE_HOST_WIN32)
    set(exe_suffix .exe)
endif()

set(payload_sources
    base/setup.c base/setup1.S base/cache.S base/tlsf.c base/start.c base/map.c
    base/map1.S base/hook.c base/fphook.c base/hmem.c base/predata.c base/symbol.c
    base/baselib.c base/sha256.c
)
file(GLOB patch_sources CONFIGURE_DEPENDS RELATIVE "${kernel}"
    "${kernel}/patch/*.c" "${kernel}/patch/common/*.c"
    "${kernel}/patch/module/*.c" "${kernel}/patch/ksyms/*.c"
)
file(GLOB_RECURSE payload_headers CONFIGURE_DEPENDS "${kernel}/*.h")
set(payload_objects)
set(payload_link_inputs)
foreach(src IN LISTS payload_sources patch_sources)
    string(REGEX REPLACE "\\.[cS]$" ".o" obj "${src}")
    get_filename_component(obj_dir "${payload_build}/${obj}" DIRECTORY)
    set(opt -O2)
    if(src STREQUAL "base/sha256.c")
        set(opt -O0)
    endif()
    add_custom_command(
        OUTPUT "${payload_build}/${obj}"
        COMMAND "${CMAKE_COMMAND}" -E make_directory "${obj_dir}"
        COMMAND "${CMAKE_C_COMPILER}" --target=aarch64-none-elf -nostdinc -fno-builtin
            -mgeneral-regs-only -ffixed-x18 -fno-stack-protector -std=gnu11 ${opt}
            "-DMORTISSU_KPM_RELEASE=${mortis_release}" "-I${CMAKE_CURRENT_SOURCE_DIR}"
            "-I${kernel}" "-I${kernel}/include" "-I${kernel}/patch/include"
            "-I${kernel}/linux" "-I${kernel}/linux/include"
            "-I${kernel}/linux/arch/arm64/include" "-I${kernel}/linux/tools/arch/arm64/include"
            -c "${kernel}/${src}" -o "${payload_build}/${obj}"
        DEPENDS "${kernel}/${src}" ${payload_headers} "${upstream}/version" mortis_version.h
        VERBATIM
    )
    list(APPEND payload_objects "${payload_build}/${obj}")
    list(APPEND payload_link_inputs "${obj}")
endforeach()

add_custom_command(
    OUTPUT "${asset_dir}/kpimg"
    COMMAND "${llvm_bin}/ld.lld${exe_suffix}" -nostdlib -static --entry=_setup_start -T "${kernel}/kpimg.lds"
        -o kpimg.elf ${payload_link_inputs}
    COMMAND "${llvm_bin}/llvm-objcopy${exe_suffix}" -O binary -S kpimg.elf "${asset_dir}/kpimg"
    WORKING_DIRECTORY "${payload_build}"
    DEPENDS ${payload_objects} "${kernel}/kpimg.lds"
    VERBATIM
)
add_custom_target(kpimg ALL DEPENDS "${asset_dir}/kpimg")
