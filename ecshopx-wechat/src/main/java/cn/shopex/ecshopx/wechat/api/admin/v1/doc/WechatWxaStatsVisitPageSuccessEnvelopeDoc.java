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
 * 仅 OpenAPI 文档；访问页面成功信封（标准 ApiResult）。
 * data 多态：yesterday → 微信响应透传；weekly/monthly → {ref_date,list,total} 聚合（list 按下标合并、total 7 指标合计）。
 * 副作用：微信 datacube 只读查询（1 或 7/30 次）+ authorizer token 获取/刷新；无本地写库。
 * @Activated(routeAlias="wechat.wxa.stats.visitpage")；POST 触发类级 @ShopLog；方法级 DINGO/DINGO_422。
 */
@Schema(name = "WechatWxaStatsVisitPageSuccessEnvelope")
public class WechatWxaStatsVisitPageSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "yesterday=微信响应透传；weekly/monthly=聚合对象（键见 WechatWxaStatsVisitPageData）")
	public WechatWxaStatsVisitPageDataDoc data;
}
