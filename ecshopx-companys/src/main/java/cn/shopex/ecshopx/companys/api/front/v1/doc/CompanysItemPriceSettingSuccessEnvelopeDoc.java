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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品价格显示设置成功信封（标准 ApiResult）。
 * **data 多态**：无值 → 默认 3 页面结构；JSON 对象 → 全量透传；**非法 JSON/null JSON → data=null（ApiResult NON_NULL 省略 data 键）**；非对象 JSON → 原值透传。类级 @FrontNoAuth（security=[]）。只读。
 */
@Schema(name = "CompanysItemPriceSettingSuccessEnvelope")
public class CompanysItemPriceSettingSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置（默认/透传对象；非法 JSON → null 省略）", oneOf = {CompanysItemPriceSettingDataDoc.class})
	public Object data;
}
