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

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.xr.compose.platform.LocalSession
import androidx.xr.compose.platform.LocalSpatialCapabilities
import com.example.helloandroidxr.R
import com.example.helloandroidxr.environment.EnvironmentController
import com.example.helloandroidxr.ui.theme.HelloAndroidXRTheme

/**
 * 环境控制按钮组
 *
 * 作用：让用户切换 XR 空间的环境模式
 * - 在 XR 模式下：显示"虚拟环境"、"透视模式"、"回到主页空间"三个按钮
 * - 在非 XR 模式下：显示"进入全空间模式"按钮（用于普通设备模拟 XR 体验）
 *
 * 这是连接用户操作和 EnvironmentController 的 UI 层
 */
@Composable
fun EnvironmentControls(modifier: Modifier = Modifier) {
    // 获取当前的 Activity 和 XR 会话
    val activity = LocalActivity.current
    val session = LocalSession.current

    // 只有会话存在且 Activity 是 ComponentActivity 时才显示控件
    if (session != null && activity is ComponentActivity) {
        // 判断是否启用了空间 UI（即是否为 XR 设备）
        val uiIsSpatialized = LocalSpatialCapabilities.current.isSpatialUiEnabled
        // 创建环境控制器（负责实际的环境切换逻辑）
        val environmentController = remember(activity) {
            EnvironmentController(session, activity.lifecycleScope)
        }

        // 预加载环境模型（提前加载到内存，避免切换时卡顿）
        val environmentModelName = "environments/green_hills_ktx2_mipmap.glb"
        environmentController.loadModelAsset(environmentModelName)

        // 圆形的按钮容器
        Surface(modifier.clip(CircleShape)) {
            Row(Modifier.width(IntrinsicSize.Min)) {
                if (uiIsSpatialized) {
                    // ----- XR 模式下的三个按钮 -----
                    // 按钮1：切换到虚拟环境（绿山场景）
                    SetVirtualEnvironmentButton {
                        environmentController.requestCustomEnvironment(
                            environmentModelName
                        )
                    }
                    // 按钮2：切换到透视模式（看到现实世界）
                    SetPassthroughButton { environmentController.requestPassthrough() }
                    // 分隔线
                    VerticalDivider(
                        modifier = Modifier
                            .height(32.dp)
                            .align(Alignment.CenterVertically),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    // 按钮3：回到主页空间（退出 Full Space）
                    RequestHomeSpaceButton { environmentController.requestHomeSpaceMode() }
                } else {
                    // ----- 非 XR 模式下的按钮 -----
                    // 请求进入 Full Space 模式（在普通设备上模拟）
                    RequestFullSpaceButton { environmentController.requestFullSpaceMode() }
                }
            }
        }
    }
}

/**
 * 设置虚拟环境按钮（图标：环境）
 */
@Composable
private fun SetVirtualEnvironmentButton(
    modifier: Modifier = Modifier, onclick: () -> Unit
) {
    IconButton(
        onClick = onclick,
        modifier = modifier
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.onSecondary, CircleShape)
            .size(56.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.environment_24px),
            contentDescription = stringResource(id = R.string.set_virtual_environment),
        )
    }
}

/**
 * 设置透视模式按钮（图标：透视）
 */
@Composable
private fun SetPassthroughButton(
    modifier: Modifier = Modifier, onclick: () -> Unit
) {
    IconButton(
        onClick = onclick,
        modifier = modifier
            .padding(top = 16.dp, bottom = 16.dp, end = 16.dp)
            .background(MaterialTheme.colorScheme.onSecondary, CircleShape)
            .size(56.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.passthrough_24px),
            contentDescription = stringResource(id = R.string.set_passthrough),
        )
    }
}

/**
 * 回到主页空间按钮（图标：Home）
 */
@Composable
private fun RequestHomeSpaceButton(onclick: () -> Unit) {
    IconButton(
        onClick = onclick,
        modifier = Modifier
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.onSecondary, CircleShape)
            .size(56.dp)
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_request_home_space),
            contentDescription = stringResource(R.string.enter_home_space_mode)
        )
    }
}

/**
 * 进入全空间模式按钮（图标：Full Space）
 */
@Composable
private fun RequestFullSpaceButton(onclick: () -> Unit) {
    IconButton(
        onClick = onclick, modifier = Modifier.padding(8.dp)
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_request_full_space),
            contentDescription = stringResource(R.string.enter_full_space_mode)
        )
    }
}

// ---- 以下为预览函数 ----
@Preview
@Composable
private fun PreviewSetVirtualEnvironmentButton() {
    HelloAndroidXRTheme {
        SetVirtualEnvironmentButton {}
    }
}

@Preview
@Composable
private fun PreviewRequestHomeSpaceButton() {
    HelloAndroidXRTheme {
        RequestHomeSpaceButton {}
    }
}

@Preview
@Composable
private fun PreviewRequestFullSpaceButton() {
    HelloAndroidXRTheme {
        RequestFullSpaceButton {}
    }
}

@Preview
@Composable
private fun PreviewSetPassthroughButton() {
    HelloAndroidXRTheme {
        SetPassthroughButton {}
    }
}