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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；某天概况趋势成功信封（标准 ApiResult）。
 * 副作用：微信 datacube 8 次只读查询（当日/前1天/前7天/前1月 × dailysummarytrend+dailyvisittrend）+ authorizer token 获取/刷新；无本地写库。
 * @Activated(routeAlias="wechat.wxa.stats.summarytrend")（**与 /summarytrend 共用 alias，operationId 以路径区分**）；POST 触发类级 @ShopLog；方法级 DINGO/DINGO_422。
 */
@Schema(name = "WechatWxaStatsSummaryByDateSuccessEnvelope")
public class WechatWxaStatsSummaryByDateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "当日指标行 + 18 环比键（键全量见 WechatWxaStatsSummaryByDateData；微信行其余键透传）")
	public WechatWxaStatsSummaryByDateDataDoc data;
}
