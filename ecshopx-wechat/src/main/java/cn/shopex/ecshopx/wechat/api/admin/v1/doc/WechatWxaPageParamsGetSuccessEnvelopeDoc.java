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
 * 仅 OpenAPI 文档；获取页面配置成功信封（标准 ApiResult）。data 双形态：name 真值 → 行数组；name 假值（null/空白/「0」）→ {list,config}。
 * 只读 DB+语言分表（商品价格回填只读）。@Activated(routeAlias="wechat.wxa.pageparams.setting.get")；方法级 DINGO；类级 @ShopLog；produces=application/json。
 */
@Schema(name = "WechatWxaPageParamsGetSuccessEnvelope")
public class WechatWxaPageParamsGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "行数组或聚合对象",
			oneOf = {WechatWxaPageParamsAggregateDoc.class, java.util.List.class})
	public Object data;
}
