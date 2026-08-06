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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.helloandroidxr.R
import com.example.helloandroidxr.viewmodel.SliderGroup

/**
 * 机器人（Bugdroid）的控制按钮面板
 *
 * 作用：提供一组按钮，让用户切换显示不同的滑块控制组（缩放、旋转、偏移、材质颜色、材质属性），
 *       以及一个“重置”按钮，用于将模型恢复为初始状态。
 *
 * @param onSliderGroupSelected 当用户点击某个功能按钮时回调，告诉外部要显示哪个滑块组
 * @param onResetModel 当用户点击“重置”按钮时回调，告诉外部恢复模型到初始状态
 * @param modifier 可选的修饰符，用于自定义布局样式
 */
@Composable
fun BugdroidControls(
    onSliderGroupSelected: (SliderGroup) -> Unit,
    onResetModel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Surface：一个带背景和圆角的容器，用于包裹按钮组
    Surface {
        // Row：水平排列左右两列按钮
        Row(
            modifier = Modifier
                .fillMaxSize(), // 填满父容器
            horizontalArrangement = Arrangement.SpaceEvenly, // 水平方向均匀分布
        ) {
            // ---- 左列：Scale（缩放）、Rotation（旋转）、Offset（偏移） ----
            Column(
                Modifier
                    .padding(25.dp)      // 内边距
                    .fillMaxHeight(),    // 填满父容器高度
                verticalArrangement = Arrangement.SpaceAround // 垂直方向均匀分布
            ) {
                Button(
                    onClick = { onSliderGroupSelected(SliderGroup.SCALE) },
                    modifier = modifier
                ) {
                    Text(text = stringResource(R.string.scale)) // “缩放”按钮
                }
                Button(
                    onClick = { onSliderGroupSelected(SliderGroup.ROTATION) },
                    modifier = modifier
                ) {
                    Text(text = stringResource(R.string.rotation)) // “旋转”按钮
                }
                Button(
                    onClick = { onSliderGroupSelected(SliderGroup.OFFSET) },
                    modifier = modifier
                ) {
                    Text(text = stringResource(R.string.offset)) // “偏移”按钮
                }
            }

            // ---- 右列：Material Colors（材质颜色）、Material Properties（材质属性）、Reset（重置） ----
            Column(
                Modifier
                    .padding(25.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = { onSliderGroupSelected(SliderGroup.MATERIAL_COLORS) },
                    modifier = modifier
                ) {
                    Text(text = stringResource(R.string.material_color)) // “材质颜色”按钮
                }
                Button(
                    onClick = { onSliderGroupSelected(SliderGroup.MATERIAL_PROPERTIES) },
                    modifier = modifier
                ) {
                    Text(text = stringResource(R.string.material_properties)) // “材质属性”按钮
                }
                Button(
                    onClick = {
                        // 点击重置按钮时：先重置模型，再隐藏所有滑块组
                        onResetModel()
                        onSliderGroupSelected(SliderGroup.NONE)
                    },
                    modifier = modifier
                ) {
                    Text(text = stringResource(R.string.reset)) // “重置”按钮
                }
            }
        }
    }
}

/**
 * 预览函数：供 Android Studio 预览界面使用
 */
@Preview
@Composable
fun BugdroidControlsPreview() {
    BugdroidControls(onSliderGroupSelected = {}, onResetModel = {})
}