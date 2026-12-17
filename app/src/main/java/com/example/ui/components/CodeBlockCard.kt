package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CodeComment
import com.example.ui.theme.CodeFunction
import com.example.ui.theme.CodeHeaderBg
import com.example.ui.theme.CodeKeyword
import com.example.ui.theme.CodeLineNumber
import com.example.ui.theme.CodeNumber
import com.example.ui.theme.CodePlainText
import com.example.ui.theme.CodeString
import com.example.ui.theme.CodeSurfaceBg
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun PythonCodeCard(
    title: String,
    code: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val clipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val highlighted = remember(code) { highlightPythonCode(code) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        color = CodeSurfaceBg,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // IDE Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CodeHeaderBg)
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Code,
                        contentDescription = null,
                        tint = CodeFunction,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = CodePlainText
                        )
                        Text(
                            text = "Python 3 · OpenCV (cv2) · NumPy",
                            style = MaterialTheme.typography.labelSmall,
                            color = CodeFunction.copy(alpha = 0.85f)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.testTag("copy_python_code_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = stringResource(
                            if (copied) R.string.action_copied else R.string.action_copy_code
                        ),
                        tint = if (copied) CodeString else CodePlainText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CodePlainText.copy(alpha = 0.78f),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            val hScroll = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScroll)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                val lines = remember(code) { code.lines() }
                Column(horizontalAlignment = Alignment.End) {
                    lines.indices.forEach { idx ->
                        Text(
                            text = "${idx + 1}",
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = CodeLineNumber
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = highlighted,
                    fontFamily = MonoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = CodePlainText
                )
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

private val pythonKeywords = setOf(
    "import", "from", "as", "def", "return", "for", "in", "if", "else", "elif",
    "while", "and", "or", "not", "True", "False", "None", "print", "range", "max", "min", "abs"
)

private val tokenRegex = Regex(
    """(#.*$)|("[^"]*"|'[^']*')|(\b(?:cv2|np)\.[A-Za-z0-9_]+\b)|(\b[A-Za-z_][A-Za-z0-9_]*\b)|(\b\d+(?:\.\d+)?\b)"""
)

private fun highlightPythonCode(code: String): AnnotatedString = buildAnnotatedString {
    val lines = code.lines()
    lines.forEachIndexed { lineIndex, line ->
        var cursor = 0
        for (match in tokenRegex.findAll(line)) {
            if (match.range.first > cursor) {
                withStyle(SpanStyle(color = CodePlainText)) {
                    append(line.substring(cursor, match.range.first))
                }
            }
            val token = match.value
            val color = when {
                match.groups[1] != null -> CodeComment
                match.groups[2] != null -> CodeString
                match.groups[3] != null -> CodeFunction
                match.groups[4] != null -> if (token in pythonKeywords) CodeKeyword else CodePlainText
                match.groups[5] != null -> CodeNumber
                else -> CodePlainText
            }
            withStyle(SpanStyle(color = color)) {
                append(token)
            }
            cursor = match.range.last + 1
        }
        if (cursor < line.length) {
            withStyle(SpanStyle(color = CodePlainText)) {
                append(line.substring(cursor))
            }
        }
        if (lineIndex < lines.lastIndex) append("\n")
    }
}
