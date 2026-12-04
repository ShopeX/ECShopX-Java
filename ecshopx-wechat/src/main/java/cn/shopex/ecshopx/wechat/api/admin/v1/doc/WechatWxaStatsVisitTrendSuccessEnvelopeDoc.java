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
 * 仅 OpenAPI 文档；访问趋势成功信封（标准 ApiResult）。
 * data 恒数组：yesterday → dailyvisittrend list 全行；weekly 首日周一 → weeklyvisittrend list 全行；monthly 首日 1 号 → monthlyvisittrend list 全行（无数据 → []）；
 * 否则逐日循环（每日 list[0] 或 7 键 0 占位）。所有行 ref_date 归一化 yyyy-MM-dd（区间取首日）。
 * 副作用：微信 datacube 只读查询（1 或 7/30 次）+ token 获取/刷新（400001 重映射 500）；无本地写库。
 * @Activated(routeAlias="wechat.wxa.stats.visittrend")；POST 触发类级 @ShopLog；方法级 DINGO/DINGO_422。
 */
@Schema(name = "WechatWxaStatsVisitTrendSuccessEnvelope")
public class WechatWxaStatsVisitTrendSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "访问趋势行数组（可空；元素固定键见 WechatWxaStatsVisitTrendRow，微信行其余键透传）")
	public java.util.List<WechatWxaStatsVisitTrendRowDoc> data;
}
