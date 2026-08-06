/*
 * Copyright 2024 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.helloandroidxr.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.helloandroidxr.ui.theme.HelloAndroidXRTheme

/**
 * 纯文本面板（占位组件）
 *
 * 作用：一个简单的文字展示组件，用于在非 XR 模式或特定条件下显示提示信息。
 * 通常用作占位符，替代复杂的交互界面。
 *
 * @param text 要显示的文本内容
 * @param modifier 修饰符
 */
@Composable
fun TextPane(text: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Text(text = text, modifier = Modifier.padding(16.dp))
    }
}

/**
 * 预览函数
 */
@Composable
@Preview
private fun MyLayOutPreview() {
    HelloAndroidXRTheme {
        TextPane(modifier = Modifier, text = "Primary")
    }
}