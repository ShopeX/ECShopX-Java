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
 * 仅 OpenAPI 文档；访问分布成功信封（标准 ApiResult）。
 * data：yesterday → 微信 getweanalysisappidvisitdistribution 响应整体透传；weekly/monthly → **逐日调用但只返回最后一天的响应**（前面各日结果丢弃，代码原样）；无响应 → []。
 * 键名由微信接口决定（仓库无固定键处理代码，不做字段枚举）。
 * 副作用：微信 datacube 只读查询（1 或 7/30 次）；无 token 预检、无本地写库。
 * @Activated(routeAlias="wechat.wxa.stats.visitdistribution")；POST 触发类级 @ShopLog；方法级 DINGO/DINGO_422。
 */
@Schema(name = "WechatWxaStatsVisitDistSuccessEnvelope")
public class WechatWxaStatsVisitDistSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "微信访问分布响应整体透传（weekly/monthly 仅最后一天；键由微信定义；无响应 → 空数组）")
	public Object data;
}
