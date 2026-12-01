/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；检测版本成功信封（**标准 ApiResult**，UpgradeController.detectVersion）。
 * data = 远端 patch 接口 data.package 节点转 Map 透传 + 本地追加 2 键，证据：
 * {@code UpgradeAgreementQueryService.detectVersion}：package.version 须非空白且 ≠"0"（否则 422「版本获取失败」）；
 * result.put("upgrade_status", remote&gt;local)（ComparableVersion 比较）；result.put("local_version", 本地显示版本)
 * （composer.json version → espier.platform-version 配置 → "-"）。
 * 已证实固定键：version（代码闸门 + 前端升级弹窗标题）、dep_product_name（前端展示，ecshopx-admin/src/view/base/index.vue:583,640）、
 * upgrade_status/local_version（本地追加）。package 节点可能含其它远端键（本地无消费证据，不列入 schema）；example 值为示意。
 * 远端请求失败/响应不可解析/status≠success → 422「获取升级版本失败，请联系管理人员」。
 * @Activated(routeAlias="espier.system.detect_version")。
 */
@Schema(name = "EspierSystemDetectVersionSuccessEnvelope")
public class EspierSystemDetectVersionSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "版本检测结果（远端 package 节点透传 + 本地追加 upgrade_status/local_version）")
	public EspierSystemDetectVersionDataDoc data;

	@Schema(name = "EspierSystemDetectVersionData")
	public static class EspierSystemDetectVersionDataDoc {

		@Schema(
				description = "远端最新版本号（package.version 透传；须非空白且 ≠\"0\"，否则本接口 422「版本获取失败」；前端升级弹窗标题展示）",
				example = "5.8.2")
		public String version;

		@Schema(description = "产品名称（package 节点透传；前端「当前产品」展示）", example = "ECShopX")
		public String dep_product_name;

		@Schema(
				description = "是否可升级（本地追加；远端 version 按 ComparableVersion 大于本地版本时 true，前端据此显示升级入口）",
				example = "true")
		public Boolean upgrade_status;

		@Schema(
				description = "本地版本显示串（本地追加；优先 platform-composer-json-path 指向的 composer.json version，"
						+ "其次 espier.platform-version 配置，均无 → \"-\"）",
				example = "5.8.1")
		public String local_version;
	}
}