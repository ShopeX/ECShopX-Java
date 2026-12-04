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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；等级手动同步响应信封（标准 ApiResult；成功与行级校验失败均 code=200）。
 * 前置校验失败走 422 嵌入（见 BizFail）。副作用：同步 HTTP 调数云网关 + 会员卡等级批量 UPSERT（kaquan）。
 * POST 触发 @ShopLog。@Activated(routeAlias="shuyun.open_platform.loyalty.grade.sync")。
 */
@Schema(name = "ShuyunLoyaltyGradeSyncSuccessEnvelope")
public class ShuyunLoyaltyGradeSyncSuccessEnvelopeDoc {

	@Schema(description = "业务码，固定 200（含 ok=false 校验失败形态）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "同步报告（成功 2 键 / 校验失败 4 键）")
	public ShuyunLoyaltyGradeSyncReportDoc data;
}
