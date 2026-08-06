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

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.helloandroidxr.R
import com.example.helloandroidxr.ui.theme.HelloAndroidXRTheme

/**
 * 搜索栏（外观组件）
 *
 * 作用：在圆形 Surface 容器中放置搜索输入框
 * 这是一个纯 UI 包装组件，实际输入逻辑在 SearchTextBox 中
 */
@Composable
fun SearchBar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Surface(modifier = modifier.clip(CircleShape)) {
        SearchTextBox(
            onSearch = { query ->
                // 搜索时显示 Toast 提示（演示功能，未实现真实搜索）
                showNotImplementedToast(
                    query = query,
                    context = context
                )
            },
            modifier = Modifier.padding(16.dp),
        )
    }
}

/**
 * 搜索输入框（核心组件）
 *
 * 作用：一个圆角文本输入框，支持：
 * - 输入搜索关键字
 * - 点击键盘的"搜索"键触发搜索
 * - 搜索后清空输入框并收起键盘
 *
 * @param onSearch 搜索回调函数，当用户触发搜索时调用
 * @param modifier 修饰符
 */
@Composable
fun SearchTextBox(
    onSearch: (query: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by remember { mutableStateOf("") } // 输入框中的文本状态
    val focusManager = LocalFocusManager.current // 用于控制焦点（聚焦/失焦）
    val keyboardController = LocalSoftwareKeyboardController.current // 用于控制软键盘

    TextField(
        value = text,
        onValueChange = { text = it }, // 用户输入时更新文本状态
        placeholder = {
            Text(
                stringResource(R.string.search_product_name), // 提示文字
            )
        },
        leadingIcon = {
            // 左侧搜索图标（装饰性，不设置 contentDescription 以忽略无障碍播报）
            Icon(
                painter = painterResource(R.drawable.search_24px),
                contentDescription = null,
            )
        },
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,   // 聚焦时下划线透明
            unfocusedIndicatorColor = Color.Transparent  // 失焦时下划线透明
        ),
        singleLine = true, // 单行输入
        // 键盘选项：将回车键改为"搜索"键
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // 键盘动作：按下"搜索"键时触发
        keyboardActions = KeyboardActions(onSearch = {
            onSearch(text)      // 调用搜索回调
            text = ""           // 清空输入框
            keyboardController?.hide() // 隐藏软键盘
            focusManager.clearFocus(force = true) // 清除焦点
        }),
        modifier = modifier
            .width(640.dp)   // 固定宽度
            .height(56.dp)   // 固定高度
            .clip(CircleShape) // 圆角
    )
}

/**
 * 显示"搜索功能未实现"的 Toast 提示
 */
private fun showNotImplementedToast(query: String, context: Context) {
    Toast.makeText(
        context, context.getString(R.string.search_is_not_implemented, query), Toast.LENGTH_SHORT
    ).show()
}

// ---- 预览函数 ----
@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun SearchTextBoxPreview() {
    HelloAndroidXRTheme {
        SearchTextBox(onSearch = {})
    }
}