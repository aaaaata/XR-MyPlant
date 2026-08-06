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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.helloandroidxr.R
import com.example.helloandroidxr.ui.theme.HelloAndroidXRTheme
import com.example.helloandroidxr.viewmodel.MAX_MATERIAL_COLOR_VALUE
import com.example.helloandroidxr.viewmodel.MAX_MATERIAL_PROP_VALUE
import com.example.helloandroidxr.viewmodel.MAX_OFFSET_VALUE
import com.example.helloandroidxr.viewmodel.MAX_SCALE_VALUE
import com.example.helloandroidxr.viewmodel.MAX_W_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.MAX_X_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.MAX_Y_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.MAX_Z_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.MIN_MATERIAL_COLOR_VALUE
import com.example.helloandroidxr.viewmodel.MIN_MATERIAL_PROP_VALUE
import com.example.helloandroidxr.viewmodel.MIN_OFFSET_VALUE
import com.example.helloandroidxr.viewmodel.MIN_SCALE_VALUE
import com.example.helloandroidxr.viewmodel.MIN_W_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.MIN_X_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.MIN_Y_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.MIN_Z_ROTATION_VALUE
import com.example.helloandroidxr.viewmodel.ModelMaterialColor
import com.example.helloandroidxr.viewmodel.ModelMaterialProperties
import com.example.helloandroidxr.viewmodel.ModelOffset
import com.example.helloandroidxr.viewmodel.ModelRotation
import com.example.helloandroidxr.viewmodel.ModelTransform
import com.example.helloandroidxr.viewmodel.SliderGroup

/**
 * 机器人（Bugdroid）的滑块控制面板
 *
 * 作用：根据用户选择的控制类型（缩放/旋转/偏移/材质颜色/材质属性），
 *       显示对应的滑块组，让用户可以通过拖动滑块精细调节模型的各项参数。
 *
 * 这是一个典型的"条件渲染"组件：根据 visibleSliderGroup 的值，
 * 决定显示哪一组滑块。
 */
@Composable
fun BugdroidSliderControls(
    visibleSliderGroup: SliderGroup,           // 当前应该显示哪一组滑块
    modelTransform: ModelTransform,            // 模型的当前变换数据
    modifier: Modifier = Modifier,
    onScaleChange: (Float) -> Unit,            // 缩放变化回调
    onRotationChange: (ModelRotation) -> Unit, // 旋转变化回调
    onOffsetChange: (ModelOffset) -> Unit,     // 偏移变化回调
    onMaterialColorChange: (ModelMaterialColor) -> Unit, // 材质颜色变化回调
    onMaterialPropertiesChange: (ModelMaterialProperties) -> Unit, // 材质属性变化回调
) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            // 根据 visibleSliderGroup 的值，显示不同的滑块组
            when (visibleSliderGroup) {
                SliderGroup.SCALE -> {
                    // 显示缩放滑块（单个滑块）
                    ScaleSlider(
                        scale = modelTransform.scale,
                        onScaleChange = onScaleChange,
                        modifier = modifier
                    )
                }

                SliderGroup.ROTATION -> {
                    // 显示旋转滑块（X、Y、Z、W 四个滑块）
                    RotationSliders(
                        rotation = modelTransform.rotation,
                        onRotationChange = onRotationChange,
                        modifier = modifier
                    )
                }

                SliderGroup.OFFSET -> {
                    // 显示偏移滑块（X、Y、Z 三个滑块）
                    OffsetSliders(
                        offset = modelTransform.offset,
                        onOffsetChange = onOffsetChange,
                        modifier = modifier
                    )
                }

                SliderGroup.MATERIAL_COLORS -> {
                    // 显示材质颜色滑块（R、G、B 三个滑块）
                    MaterialColorSliders(
                        materialColor = modelTransform.materialColor,
                        onMaterialColorChange = onMaterialColorChange,
                        modifier = modifier
                    )
                }

                SliderGroup.MATERIAL_PROPERTIES -> {
                    // 显示材质属性滑块（Metallic、Roughness 两个滑块）
                    MaterialPropertySliders(
                        materialProperties = modelTransform.materialProperties,
                        onMaterialPropertiesChange = onMaterialPropertiesChange,
                        modifier = modifier
                    )
                }

                else -> {
                    // 未选择任何功能时，显示提示文字
                    Text(text = stringResource(R.string.please_select))
                }
            }
        }
    }
}

/**
 * 缩放滑块：单个滑块控制模型的整体缩放
 * 范围：MIN_SCALE_VALUE（0.1）~ MAX_SCALE_VALUE（5.0）
 */
@Composable
fun ScaleSlider(
    scale: Float,
    onScaleChange: (Float) -> Unit,
    modifier: Modifier
) {
    Text(text = stringResource(R.string.change_scale))

    Spacer(modifier.padding(25.dp))

    Text(text = stringResource(R.string.scale))
    Slider(
        value = scale,
        onValueChange = onScaleChange,
        valueRange = MIN_SCALE_VALUE..MAX_SCALE_VALUE,
        modifier = Modifier.padding()
    )
    Text(text = "%.2f".format(scale)) // 显示当前值（保留两位小数）
}

/**
 * 旋转滑块：X、Y、Z、W 四个滑块控制模型的四元数旋转
 * 四元数（Quaternion）是 3D 中表示旋转的数学工具，W 是实部
 */
@Composable
fun RotationSliders(
    rotation: ModelRotation,
    onRotationChange: (ModelRotation) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(text = stringResource(R.string.change_rotation))
        Spacer(modifier = Modifier.padding(10.dp))

        // X 轴旋转
        Text(text = stringResource(R.string.x_rotation))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Slider(
                value = rotation.x,
                onValueChange = { newX -> onRotationChange(rotation.copy(x = newX)) },
                valueRange = MIN_X_ROTATION_VALUE..MAX_X_ROTATION_VALUE,
                modifier = Modifier.weight(.7f)
            )
            Text(text = "%.2f".format(rotation.x))
        }
        // Y 轴旋转
        Text(text = stringResource(R.string.y_rotation))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Slider(
                value = rotation.y,
                onValueChange = { newY -> onRotationChange(rotation.copy(y = newY)) },
                valueRange = MIN_Y_ROTATION_VALUE..MAX_Y_ROTATION_VALUE,
                modifier = Modifier.weight(.7f)
            )
            Text(text = "%.2f".format(rotation.y))
        }
        // Z 轴旋转
        Text(text = stringResource(R.string.z_rotation))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Slider(
                value = rotation.z,
                onValueChange = { newZ -> onRotationChange(rotation.copy(z = newZ)) },
                valueRange = MIN_Z_ROTATION_VALUE..MAX_Z_ROTATION_VALUE,
                modifier = Modifier.weight(.7f)
            )
            Spacer(modifier = Modifier.padding(10.dp))
            Text(text = "%.2f".format(rotation.z))
        }
        // W（实部）旋转
        Text(text = stringResource(R.string.w_rotation))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Slider(
                value = rotation.w,
                onValueChange = { newW -> onRotationChange(rotation.copy(w = newW)) },
                valueRange = MIN_W_ROTATION_VALUE..MAX_W_ROTATION_VALUE,
                modifier = Modifier.weight(.7f)
            )
            Spacer(modifier = Modifier.padding(10.dp))
            Text(text = "%.2f".format(rotation.w))
        }
    }
}

/**
 * 偏移滑块：X、Y、Z 三个滑块控制模型在空间中的位置偏移
 * 单位：dp（密度无关像素），在 3D 空间中会被转换为米
 */
@Composable
fun OffsetSliders(
    offset: ModelOffset,
    onOffsetChange: (ModelOffset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(text = stringResource(R.string.change_offset))
        Spacer(modifier = Modifier.padding(10.dp))

        // X 轴偏移
        Text(text = stringResource(R.string.x_offset))
        Slider(
            value = offset.x,
            onValueChange = { newX -> onOffsetChange(offset.copy(x = newX)) },
            valueRange = MIN_OFFSET_VALUE..MAX_OFFSET_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(offset.x))

        // Y 轴偏移
        Text(text = stringResource(R.string.y_offset))
        Slider(
            value = offset.y,
            onValueChange = { newY -> onOffsetChange(offset.copy(y = newY)) },
            valueRange = MIN_OFFSET_VALUE..MAX_OFFSET_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(offset.y))

        // Z 轴偏移
        Text(text = stringResource(R.string.z_offset))
        Slider(
            value = offset.z,
            onValueChange = { newZ -> onOffsetChange(offset.copy(z = newZ)) },
            valueRange = MIN_OFFSET_VALUE..MAX_OFFSET_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(offset.z))
    }
}

/**
 * 材质颜色滑块：R、G、B 三个滑块控制模型材质的颜色
 * 范围：0.0 ~ 1.0（对应 RGB 颜色通道）
 */
@Composable
fun MaterialColorSliders(
    materialColor: ModelMaterialColor,
    onMaterialColorChange: (ModelMaterialColor) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(text = stringResource(R.string.change_material_color))
        Spacer(modifier = Modifier.padding(10.dp))

        // R（红色）通道
        Text(text = stringResource(R.string.r_material))
        Slider(
            value = materialColor.x,
            onValueChange = { newX -> onMaterialColorChange(materialColor.copy(x = newX)) },
            valueRange = MIN_MATERIAL_COLOR_VALUE..MAX_MATERIAL_COLOR_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(materialColor.x))

        // G（绿色）通道
        Text(text = stringResource(R.string.g_material))
        Slider(
            value = materialColor.y,
            onValueChange = { newY -> onMaterialColorChange(materialColor.copy(y = newY)) },
            valueRange = MIN_MATERIAL_COLOR_VALUE..MAX_MATERIAL_COLOR_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(materialColor.y))

        // B（蓝色）通道
        Text(text = stringResource(R.string.b_material))
        Slider(
            value = materialColor.z,
            onValueChange = { newZ -> onMaterialColorChange(materialColor.copy(z = newZ)) },
            valueRange = MIN_MATERIAL_COLOR_VALUE..MAX_MATERIAL_COLOR_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(materialColor.z))
    }
}

/**
 * 材质属性滑块：Metallic（金属度）和 Roughness（粗糙度）
 * 这两个参数是 PBR 材质的核心控制项
 */
@Composable
fun MaterialPropertySliders(
    materialProperties: ModelMaterialProperties,
    onMaterialPropertiesChange: (ModelMaterialProperties) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(text = stringResource(R.string.change_material_factors))
        Spacer(modifier = Modifier.padding(10.dp))

        // 金属度：0=完全非金属（如塑料），1=完全金属（如钢铁）
        Text(text = stringResource(R.string.metallic))
        Slider(
            value = materialProperties.metallic,
            onValueChange = { newMetallic ->
                onMaterialPropertiesChange(
                    materialProperties.copy(
                        metallic = newMetallic
                    )
                )
            },
            valueRange = MIN_MATERIAL_PROP_VALUE..MAX_MATERIAL_PROP_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(materialProperties.metallic))

        // 粗糙度：0=完全光滑（如镜面），1=完全粗糙（如磨砂表面）
        Text(text = stringResource(R.string.roughness))
        Slider(
            value = materialProperties.roughness,
            onValueChange = { newRoughness ->
                onMaterialPropertiesChange(
                    materialProperties.copy(
                        roughness = newRoughness
                    )
                )
            },
            valueRange = MIN_MATERIAL_PROP_VALUE..MAX_MATERIAL_PROP_VALUE,
            modifier = Modifier.padding()
        )
        Text(text = "%.2f".format(materialProperties.roughness))
    }
}

// ---- 以下为预览函数（供 Android Studio 预览） ----
@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun ScaleSliderPreview() {
    HelloAndroidXRTheme {
        ScaleSlider(
            scale = 1f,
            onScaleChange = {},
            modifier = Modifier
        )
    }
}

@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun RotationSlidersPreview() {
    HelloAndroidXRTheme {
        RotationSliders(
            rotation = ModelRotation(0f, 0f, 0f, 1f),
            onRotationChange = {}
        )
    }
}

@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun OffsetSlidersPreview() {
    HelloAndroidXRTheme {
        OffsetSliders(
            offset = ModelOffset(0f, 0f, 0f),
            onOffsetChange = {}
        )
    }
}

@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun MaterialColorSlidersPreview() {
    HelloAndroidXRTheme {
        MaterialColorSliders(
            materialColor = ModelMaterialColor(0.5f, 0.5f, 0.5f),
            onMaterialColorChange = {},
            modifier = Modifier
        )
    }
}

@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun MaterialPropertySlidersPreview() {
    HelloAndroidXRTheme {
        MaterialPropertySliders(
            materialProperties = ModelMaterialProperties(0.5f, 0.5f, 0.5f),
            onMaterialPropertiesChange = {},
            modifier = Modifier
        )
    }
}

@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun BugdroidSliderControlsPreview() {
    HelloAndroidXRTheme {
        BugdroidSliderControls(
            visibleSliderGroup = SliderGroup.SCALE,
            modelTransform = ModelTransform(
                scale = 1f,
                rotation = ModelRotation(0f, 0f, 0f, 1f),
                offset = ModelOffset(0f, 0f, 0f),
                materialColor = ModelMaterialColor(0.5f, 0.5f, 0.5f),
                materialProperties = ModelMaterialProperties(0.5f, 0.5f, 0.5f)
            ),
            onScaleChange = {},
            onRotationChange = {},
            onOffsetChange = {},
            onMaterialColorChange = {},
            onMaterialPropertiesChange = {}
        )
    }
}