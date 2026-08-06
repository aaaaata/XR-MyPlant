/*
 * Copyright 2025 The Android Open Source Project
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

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.xr.compose.platform.LocalSession
import androidx.xr.compose.spatial.PlanarEmbeddedSubspace
import androidx.xr.compose.subspace.SpatialGltfModel
import androidx.xr.compose.subspace.SpatialGltfModelAnimation
import androidx.xr.compose.subspace.SpatialGltfModelSource
import androidx.xr.compose.subspace.draw.scale
import androidx.xr.compose.subspace.layout.SubspaceModifier
import androidx.xr.compose.subspace.layout.onSizeChanged
import androidx.xr.compose.subspace.rememberSpatialGltfModelState
import androidx.xr.compose.unit.Meter
import androidx.xr.runtime.math.Vector4
import androidx.xr.scenecore.AlphaMode
import androidx.xr.scenecore.KhronosPbrMaterial
import androidx.xr.scenecore.Texture
import com.example.helloandroidxr.viewmodel.ModelTransform
import java.nio.file.Paths
import kotlin.io.path.Path

// Bugdroid 模型的高度（米），用于计算缩放比例
private const val bugdroidHeight = 2.08f

// 模型在可用布局高度中所占的比例（0.5 表示占一半高度）
private const val fillRatio = 0.5f

/**
 * 3D 机器人模型（Bugdroid）的加载和显示组件
 *
 * 这是整个项目中最核心的 3D 渲染组件，它负责：
 * 1. 从 assets 加载 .glb 格式的 3D 模型文件
 * 2. 应用自定义的 PBR 材质（颜色、金属度、粗糙度等）
 * 3. 控制模型的播放/停止动画
 * 4. 将 3D 模型嵌入到 2D 布局中（通过 PlanarEmbeddedSubspace）
 *
 * @param modelTransform 模型的变换数据（缩放、旋转、偏移、材质颜色、材质属性）
 * @param showBugdroid 是否显示模型
 * @param animateBugdroid 是否播放模型的动画
 * @param modifier 3D 空间修饰符，用于控制模型在空间中的位置和交互行为
 */
@SuppressLint("NewApi", "RestrictedApi")
@Composable
fun BugdroidModel(
    modelTransform: ModelTransform,
    showBugdroid: Boolean,
    animateBugdroid: Boolean,
    modifier: SubspaceModifier = SubspaceModifier,
) {
    // 获取当前的 XR 会话（用于与 XR 运行时交互）
    val xrSession = LocalSession.current
    // 获取屏幕密度（用于像素和米之间的单位换算）
    val density = LocalDensity.current
    // 根据布局大小计算出的缩放比例
    var scaleFromLayout by remember { mutableFloatStateOf(1f) }

    // 只有 XR 会话存在且显示开关为 true 时才渲染模型
    if (xrSession != null && showBugdroid) {
        // ----- 步骤1：加载 glTF 模型 -----
        // rememberSpatialGltfModelState：加载并缓存 3D 模型的状态
        // 模型文件路径：assets/models/bugdroid_animated_wave.glb
        val bugdroidModelState = rememberSpatialGltfModelState(
            source = SpatialGltfModelSource.fromPath(
                Paths.get("models/plant.glb")
            )
        )

        /*
        // ----- 步骤2：查找模型中的特定节点（用于材质覆盖） -----
        // 在 glTF 模型中，每个部件都是一个"节点"，这里找到名为 "Droid_Solo:Bugdroid" 的节点
        val bugdroidNode = remember(bugdroidModelState.nodes) {
            bugdroidModelState.nodes.find { it.name == "Droid_Solo:Bugdroid" }
        }

        // ----- 步骤3：创建和配置 PBR 材质 -----
        // PBR（Physically Based Rendering）：基于物理的渲染，让材质更真实
        var pbrMaterial by remember { mutableStateOf<KhronosPbrMaterial?>(null) }

        // LaunchedEffect：在 xrSession 或 bugdroidNode 变化时执行（只会执行一次）
        LaunchedEffect(xrSession, bugdroidNode) {
            val material = pbrMaterial ?: KhronosPbrMaterial.create(
                session = xrSession,
                alphaMode = AlphaMode.OPAQUE // 不透明模式
            ).also {
                pbrMaterial = it
                // 加载一张白色纹理（用于展示基础颜色的效果）
                val texture = Texture.create(
                    session = xrSession,
                    path = Path("textures/white.png")
                )

                // 设置遮挡纹理和环境光遮蔽强度
                it.setOcclusionTexture(
                    texture = texture,
                    strength = modelTransform.materialProperties.ambientOcclusion
                )

                // 设置基础颜色（RGBA 四通道）
                it.setBaseColorFactor(
                    Vector4(
                        x = modelTransform.materialColor.x,
                        y = modelTransform.materialColor.y,
                        z = modelTransform.materialColor.z,
                        w = modelTransform.materialColor.w
                    )
                )
                // 设置金属度（0=非金属，1=金属）
                it.setMetallicFactor(modelTransform.materialProperties.metallic)
                // 设置粗糙度（0=光滑，1=粗糙）
                it.setRoughnessFactor(modelTransform.materialProperties.roughness)
            }

            // 将自定义材质覆盖到目标节点上（替换原来的材质）
            bugdroidNode?.setMaterialOverride(
                material = material
            )
        }

        // ----- 步骤4：响应材质颜色的变化 -----
        // 当用户在滑块中调整颜色时，更新材质的 BaseColor
        LaunchedEffect(modelTransform.materialColor, pbrMaterial) {
            pbrMaterial?.setBaseColorFactor(
                Vector4(
                    x = modelTransform.materialColor.x,
                    y = modelTransform.materialColor.y,
                    z = modelTransform.materialColor.z,
                    w = modelTransform.materialColor.w
                )
            )
        }

        // ----- 步骤5：响应金属度的变化 -----
        LaunchedEffect(modelTransform.materialProperties.metallic, pbrMaterial) {
            pbrMaterial?.setMetallicFactor(modelTransform.materialProperties.metallic)
        }

        // ----- 步骤6：响应粗糙度的变化 -----
        LaunchedEffect(modelTransform.materialProperties.roughness, pbrMaterial) {
            pbrMaterial?.setRoughnessFactor(modelTransform.materialProperties.roughness)
        }

        // ----- 步骤7：控制模型的动画 -----
        LaunchedEffect(bugdroidModelState.animations) {
            // 找到名为 "Armature|Take 001|BaseLayer" 的动画
            val animation = bugdroidModelState.animations.find {
                it.name == "Armature|Take 001|BaseLayer"
            }
            if (animateBugdroid) {
                // 如果动画未播放，则循环播放
                if (animation?.animationState != SpatialGltfModelAnimation.AnimationState.Playing) {
                    animation?.loop()
                }
            } else {
                // 停止动画
                animation?.stop()
            }
        }


         */
        // ----- 步骤8：将 3D 模型嵌入到 2D 布局中 -----
        // PlanarEmbeddedSubspace：在 2D Compose 布局中嵌入一个 3D 子空间
        // 这是让 3D 模型像普通 Compose 组件一样参与布局的关键

        PlanarEmbeddedSubspace {
            SpatialGltfModel(
                state = bugdroidModelState,
                modifier = modifier
                    // onSizeChanged：当布局尺寸变化时，计算模型的大小
                    .onSizeChanged { size ->
                        // 将像素高度转换为米
                        val scaleToFillLayoutHeight = Meter
                            .fromPixel(size.height.toFloat(), density).toM() / bugdroidHeight
                        // 限制缩放比例，让模型只占布局高度的一半（fillRatio）
                        scaleFromLayout = scaleToFillLayoutHeight * fillRatio
                    }
                    // 应用缩放：布局自适应缩放 × 用户手动调节的缩放
                    .scale(scaleFromLayout * modelTransform.scale)
            )
        }
    }
}