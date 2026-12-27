#pragma once

// ImGuiColorTextEdit uses imgui_internal.h and is built as a separate DLL.
// Resolve the implicit context through the ImGui DLL instead of referencing
// its GImGui data symbol directly.
#ifndef GImGui
#define GImGui ImGui::GetCurrentContext()
#endif

// ImGui is imported, but TextEditor and TextDiff are built in this DLL.
// Both upstream headers reuse IMGUI_API for their own declarations.
#define IMGUI_DEFINE_MATH_OPERATORS
#include "imgui.h"
#include "imgui_internal.h"
#undef IMGUI_API
#define IMGUI_API
