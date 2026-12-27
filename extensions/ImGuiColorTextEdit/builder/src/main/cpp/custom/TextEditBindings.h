#pragma once

#include "TextEditCustom.h"

// Keep the generated aliases distinct from the upstream C++ names.
namespace TextEditorWrapper {
    using JTextEditor = TextEditor;
    using JTextDiff = TextDiff;
    using JTextEditorLineBreakConfig = TextEditorLineBreakConfig;
}
#define TextEditor JTextEditor
#define TextDiff JTextDiff
#define TextEditorLineBreakConfig JTextEditorLineBreakConfig
