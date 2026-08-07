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

package com.example.helloandroidxr.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import androidx.xr.compose.platform.LocalSpatialCapabilities
import androidx.xr.compose.platform.LocalSpatialConfiguration
import androidx.xr.compose.spatial.ContentEdge
import androidx.xr.compose.spatial.Orbiter
import androidx.xr.compose.spatial.Subspace
import androidx.xr.compose.subspace.SpatialColumn
import androidx.xr.compose.subspace.SpatialPanel
import androidx.xr.compose.subspace.SpatialRow
import androidx.xr.compose.subspace.draw.alpha
import androidx.xr.compose.subspace.layout.SubspaceModifier
import androidx.xr.compose.subspace.layout.fillMaxSize
import androidx.xr.compose.subspace.layout.fillMaxWidth
import androidx.xr.compose.subspace.layout.height
import androidx.xr.compose.subspace.layout.offset
import androidx.xr.compose.subspace.layout.padding
import androidx.xr.compose.subspace.layout.resizable
import androidx.xr.compose.subspace.layout.rotate
import androidx.xr.compose.subspace.layout.size
import androidx.xr.compose.subspace.layout.transformingMovable
import androidx.xr.compose.subspace.layout.width
import androidx.xr.runtime.math.Quaternion
import com.example.helloandroidxr.R
import com.example.helloandroidxr.ui.components.BugdroidControls
import com.example.helloandroidxr.ui.components.BugdroidModel
import com.example.helloandroidxr.ui.components.BugdroidSliderControls
import com.example.helloandroidxr.ui.components.EnvironmentControls
import com.example.helloandroidxr.ui.components.SearchBar
import com.example.helloandroidxr.ui.components.TextPane
import com.example.helloandroidxr.viewmodel.BugdroidUiState
import com.example.helloandroidxr.viewmodel.BugdroidViewModel
import com.example.helloandroidxr.viewmodel.ModelMaterialColor
import com.example.helloandroidxr.viewmodel.ModelMaterialProperties
import com.example.helloandroidxr.viewmodel.ModelOffset
import com.example.helloandroidxr.viewmodel.ModelRotation
import com.example.helloandroidxr.viewmodel.SliderGroup
import kotlinx.coroutines.launch

// ═══════════════════════════════════════════════════════════════
// 1. 应用主入口：HelloAndroidXRApp
// 作用：根据设备能力（是否支持空间UI）选择不同的布局
// ═══════════════════════════════════════════════════════════════
@Composable
fun HelloAndroidXRApp() {
    // 创建 ViewModel，它负责管理所有UI状态（如机器人是否显示、位置等）
    val viewModel = BugdroidViewModel()
    // 收集UI状态，当状态变化时，界面会自动重组更新
    val uiState by viewModel.uiState.collectAsState()

    // 判断当前设备是否支持空间UI（即是否为XR设备）
    if (LocalSpatialCapabilities.current.isSpatialUiEnabled) {
        // --- XR 设备：使用3D空间布局 ---
        SpatialLayout(
            // 主要区域：显示3D机器人模型和控制按钮
            primaryContent = {
                PrimaryContent(
                    uiState = uiState,
                    onShowBugdroidToggle = viewModel::updateShowBugdroid,
                    onAnimateBugdroidToggle = viewModel::updateAnimateBugdroid
                )
            },
            // 第一个辅助面板：显示功能按钮（缩放、旋转、复位等）
            firstSupportingContent = {
                BlockOfContentOne(
                    showBugdroid = uiState.showBugdroid,
                    onSliderGroupSelected = viewModel::updateShownSliderGroup,
                    onResetModel = viewModel::resetModel
                )
            },
            // 第二个辅助面板：显示滑块控制条（调节大小、位置、颜色等）
            secondSupportingContent = {
                BlockOfContentTwo(
                    uiState = uiState,
                    showBugdroid = uiState.showBugdroid,
                    onScaleChange = viewModel::updateScale,
                    onRotationChange = viewModel::updateRotation,
                    onOffsetChange = viewModel::updateOffset,
                    onMaterialColorChange = viewModel::updateMaterialColor,
                    onMaterialPropertiesChange = viewModel::updateMaterialProperties
                )
            }
        )
    } else {
        // --- 非XR设备（如手机、平板）：使用2D双栏布局 ---
        NonSpatialTwoPaneLayout(
            /*
            // 辅助面板（右侧或下方）
            secondaryPane = {
                BlockOfContentOne(
                    modifier = Modifier.height(240.dp),
                    showBugdroid = uiState.showBugdroid,
                    onSliderGroupSelected = viewModel::updateShownSliderGroup,
                    onResetModel = viewModel::resetModel
                )
                BlockOfContentTwo(
                    uiState = uiState,
                    showBugdroid = uiState.showBugdroid,
                    onScaleChange = viewModel::updateScale,
                    onRotationChange = viewModel::updateRotation,
                    onOffsetChange = viewModel::updateOffset,
                    onMaterialColorChange = viewModel::updateMaterialColor,
                    onMaterialPropertiesChange = viewModel::updateMaterialProperties
                )
            },

             */
            // 主面板（左侧或上方）
            primaryPane = {
                PrimaryContent(
                    uiState = uiState,
                    onShowBugdroidToggle = viewModel::updateShowBugdroid,
                    onAnimateBugdroidToggle = viewModel::updateAnimateBugdroid
                )
            }
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// 2. 空间布局：SpatialLayout（仅XR设备使用）
// 作用：将内容放置在3D空间面板（SpatialPanel）中，支持拖拽和缩放
// ═══════════════════════════════════════════════════════════════
@Composable
private fun SpatialLayout(
    primaryContent: @Composable () -> Unit,          // 主要区域内容
    firstSupportingContent: @Composable () -> Unit,  // 第一个辅助区域内容
    secondSupportingContent: @Composable () -> Unit  // 第二个辅助区域内容
) {
    // 创建透明度动画，让面板出现时有淡入效果
    val animatedAlpha = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        launch {
            animatedAlpha.animateTo(
                1.0f,
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            )
        }
    }

    // Subspace：3D空间的根容器
    Subspace {
        // SpatialRow：在3D空间中水平排列子项
        SpatialRow(modifier = SubspaceModifier.size(408.dp)) {

            /*
            // --- 左侧列：放置两个辅助面板 ---
            SpatialColumn(modifier = SubspaceModifier.width(400.dp)) {
                // 第一个辅助面板（功能按钮）
                // transformingMovable()：面板本身可拖拽移动
                // resizable()：面板本身可缩放
                SpatialPanel(
                    SubspaceModifier
                        .alpha(animatedAlpha.value)
                        .size(400.dp)
                        .padding(bottom = 16.dp)
                        .transformingMovable()
                        .resizable(),
                ) {
                    firstSupportingContent()
                }
                // 第二个辅助面板（滑块控制条）
                SpatialPanel(
                    SubspaceModifier
                        .alpha(animatedAlpha.value)
                        .weight(1f)
                        .transformingMovable()
                        .resizable(),
                ) {
                    secondSupportingContent()
                }
            }

             */

            // --- 右侧列：显示主要内容和3D模型 ---
            SpatialPanel(
                modifier = SubspaceModifier
                    .alpha(animatedAlpha.value)
                    .fillMaxSize()
                    .padding(end = 16.dp)
                    .transformingMovable()
                    .resizable(),
            ) {
                Column {
                    TopAppBar()    // 顶部栏：搜索框 + 环境切换
                    primaryContent() // 主要内容：机器人 + 控制按钮
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// 3. 非空间布局：NonSpatialTwoPaneLayout（手机/平板使用）
// 作用：将内容分为左右或上下两栏，采用2D传统布局
// ═══════════════════════════════════════════════════════════════
@Composable
private fun NonSpatialTwoPaneLayout(
    primaryPane: @Composable () -> Unit,
    //secondaryPane: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true).windowSizeClass
) {
    // 淡入动画
    val animatedAlpha = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        launch {
            animatedAlpha.animateTo(
                1.0f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
    }

    Column(
        modifier = modifier
            .alpha(animatedAlpha.value)
            .padding(16.dp)
            .systemBarsPadding()
    ) {
        TopAppBar()
        Spacer(Modifier.height(16.dp))
        // 根据屏幕宽度决定是左右并排还是上下排列
        if (windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND)) {
            TopAndBottomPaneLayout(primaryPane)
        } else {
            SideBySidePaneLayout(primaryPane)
        }

    }
}

// ═══════════════════════════════════════════════════════════════
// 4. 辅助布局组件：左右并排 / 上下排列
// 仅供 NonSpatialTwoPaneLayout 内部使用
// ═══════════════════════════════════════════════════════════════
@Composable
private fun SideBySidePaneLayout(
    primaryPane: @Composable () -> Unit,
    //secondaryPane: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier) {
        /*
        Surface(Modifier.width(400.dp).clip(RoundedCornerShape(16.dp))) {
            Column { secondaryPane() }
        }


        Spacer(Modifier.width(16.dp))

         */
        Surface(modifier.clip(RoundedCornerShape(16.dp))) {
            primaryPane()
        }
    }
}

@Composable
private fun TopAndBottomPaneLayout(
    primaryPane: @Composable () -> Unit,
    //secondaryPane: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.verticalScroll(rememberScrollState())) {
        Surface(Modifier.requiredHeight(500.dp)) { primaryPane() }
        /*
        Spacer(Modifier.height(16.dp))
        Surface(Modifier.requiredHeight(500.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))) {
            Column { secondaryPane() }
        }

         */
    }
}

// ═══════════════════════════════════════════════════════════════
// 5. 顶部栏：TopAppBar
// 作用：显示搜索框（左侧）和环境切换按钮（右侧）
// 在XR模式下，它们会变成 Orbiter（轨道悬浮组件）
// ═══════════════════════════════════════════════════════════════
@Suppress("DEPRECATION")
@Composable
private fun TopAppBar() {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.height(IntrinsicSize.Min).fillMaxWidth()
    ) {
        /*
        Spacer(Modifier.weight(1f))
        // Orbiter：悬浮在空间边缘的组件，类似“轨道卫星”
        Orbiter(
            position = ContentEdge.Top,
            offset = dimensionResource(R.dimen.top_ornament_padding),
            alignment = Alignment.Start
        ) {
            SearchBar() // 搜索框（演示功能，无实际搜索逻辑）
        }

         */
        Spacer(Modifier.weight(1f))
        Orbiter(
            position = ContentEdge.Top,
            offset = dimensionResource(R.dimen.top_ornament_padding),
            alignment = Alignment.End
        ) {
            EnvironmentControls() // 环境切换按钮（虚拟/现实背景切换）
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// 6. 主要内容：PrimaryContent
// 作用：显示3D机器人模型，以及“显示/隐藏”和“动画/停止”两个按钮
// ═══════════════════════════════════════════════════════════════
@Composable
private fun PrimaryContent(
    uiState: BugdroidUiState,
    onShowBugdroidToggle: () -> Unit,
    onAnimateBugdroidToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (LocalSpatialCapabilities.current.isSpatialUiEnabled) {
        // 根据状态决定按钮文字
        val showStringResId = if (uiState.showBugdroid) R.string.hide_bugdroid else R.string.show_bugdroid
        val animateStringResId = if (uiState.animateBugdroid) R.string.stop_animation_bugdroid else R.string.animate_bugdroid
        val modelTransform = uiState.modelTransform // 从ViewModel获取模型变换数据

        Surface(modifier.fillMaxSize()) {
            Column(modifier.padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // 按钮1：显示/隐藏机器人
                Box(modifier.padding(48.dp), contentAlignment = Alignment.Center) {
                    Button(onClick = onShowBugdroidToggle, modifier = modifier) {
                        Text(text = stringResource(id = showStringResId))
                    }
                }
                /*
                // 按钮2：播放/停止动画（仅在机器人显示时可见）
                Box(modifier.padding(48.dp), contentAlignment = Alignment.Center) {
                    if (uiState.showBugdroid) {
                        Button(onClick = onAnimateBugdroidToggle, modifier = modifier) {
                            Text(text = stringResource(id = animateStringResId))
                        }
                    }
                }

                 */
                // ⭐ 核心：3D机器人模型
                BugdroidModel(
                    modelTransform = modelTransform,
                    showBugdroid = uiState.showBugdroid,
                    animateBugdroid = uiState.animateBugdroid,
                    modifier = SubspaceModifier
                        .fillMaxSize()
                        // ⭐ 关键：让模型本身可拖拽移动（盆栽项目也需要这个）
                        .transformingMovable()
                        // 应用旋转（四元数）
                        .rotate(
                            Quaternion(
                                x = modelTransform.rotation.x,
                                y = modelTransform.rotation.y,
                                z = modelTransform.rotation.z,
                                w = modelTransform.rotation.w
                            )
                        )
                        // 应用位置偏移（相对于面板）
                        .offset(
                            x = modelTransform.offset.x.dp,
                            y = modelTransform.offset.y.dp,
                            z = modelTransform.offset.z.dp
                        )
                )
            }
        }
    } else {
        // 非XR模式：仅显示一个文本面板
        TextPane(text = stringResource(R.string.primary_content), modifier = modifier.clip(RoundedCornerShape(16.dp)))
    }
}

// ═══════════════════════════════════════════════════════════════
// 7. 辅助内容块：BlockOfContentOne / BlockOfContentTwo
// 作用：在XR模式下显示控制按钮和滑块，否则显示占位文本
// ═══════════════════════════════════════════════════════════════
@Composable
private fun BlockOfContentOne(
    modifier: Modifier = Modifier,
    showBugdroid: Boolean,
    onSliderGroupSelected: (SliderGroup) -> Unit,
    onResetModel: () -> Unit
) {
    if (LocalSpatialConfiguration.current.hasXrSpatialFeature && showBugdroid) {
        BugdroidControls(
            onSliderGroupSelected = onSliderGroupSelected,
            onResetModel = {
                onResetModel()
                onSliderGroupSelected(SliderGroup.NONE)
            },
            modifier = modifier
        )
    } else {
        TextPane(stringResource(R.string.block_of_content_1), modifier = modifier.fillMaxHeight())
    }
}

@Composable
private fun BlockOfContentTwo(
    modifier: Modifier = Modifier,
    uiState: BugdroidUiState,
    showBugdroid: Boolean,
    onScaleChange: (Float) -> Unit,
    onRotationChange: (ModelRotation) -> Unit,
    onOffsetChange: (ModelOffset) -> Unit,
    onMaterialColorChange: (ModelMaterialColor) -> Unit,
    onMaterialPropertiesChange: (ModelMaterialProperties) -> Unit,
) {
    if (LocalSpatialConfiguration.current.hasXrSpatialFeature && showBugdroid) {
        BugdroidSliderControls(
            visibleSliderGroup = uiState.visibleSliderGroup,
            modelTransform = uiState.modelTransform,
            onScaleChange = onScaleChange,
            onRotationChange = onRotationChange,
            onOffsetChange = onOffsetChange,
            onMaterialColorChange = onMaterialColorChange,
            onMaterialPropertiesChange = onMaterialPropertiesChange,
            modifier = modifier
        )
    } else {
        TextPane(stringResource(R.string.block_of_content_2), modifier = modifier.fillMaxHeight())
    }
}

// ═══════════════════════════════════════════════════════════════
// 8. 预览函数（供Android Studio预览界面使用）
// ═══════════════════════════════════════════════════════════════
@Composable
@Preview(device = "spec:width=1920dp,height=1080dp,dpi=160")
@Preview(device = "spec:width=411dp,height=891dp")
fun AppLayoutPreview() {
    HelloAndroidXRApp()
}