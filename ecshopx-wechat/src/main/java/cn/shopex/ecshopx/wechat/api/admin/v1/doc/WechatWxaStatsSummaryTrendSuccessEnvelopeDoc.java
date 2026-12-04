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
 * 仅 OpenAPI 文档；概况趋势成功信封（标准 ApiResult）。
 * data 恒数组：yesterday → dailysummarytrend list 全行透传（首行 ref_date 覆盖 yyyy-MM-dd；无数据 → []）；
 * weekly/monthly → 逐日循环（每日 list[0] 或 4 键 0 占位，ref_date=yyyy-MM-dd）。
 * 副作用：微信 datacube 只读查询（1 或 7/30 次）；无 token 预检、无本地写库。
 * @Activated(routeAlias="wechat.wxa.stats.summarytrend"，与 /summarybydate 共用)；POST 触发类级 @ShopLog；方法级 DINGO/DINGO_422。
 */
@Schema(name = "WechatWxaStatsSummaryTrendSuccessEnvelope")
public class WechatWxaStatsSummaryTrendSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "概况趋势行数组（可空；元素固定键见 WechatWxaStatsSummaryTrendRow，微信行其余键透传）")
	public java.util.List<WechatWxaStatsSummaryTrendRowDoc> data;
}
