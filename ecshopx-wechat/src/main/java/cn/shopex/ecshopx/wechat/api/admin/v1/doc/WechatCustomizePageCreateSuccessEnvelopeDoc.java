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
 * 仅 OpenAPI 文档；增加自定义页面成功信封（标准 ApiResult）。data oneOf：11 键行（成功）或重复启用 3 键对象（my 冲突，外层仍 200）。
 * 副作用：INSERT weapp_customize_page。**无 @Activated**；类级 @AdminAuth+@ShopLog；produces=application/json。
 */
@Schema(name = "WechatCustomizePageCreateSuccessEnvelope")
public class WechatCustomizePageCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，固定 200（含重复启用形态）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "成功行（11 键）或重复启用对象（3 键）",
			oneOf = {WechatCustomizePageCreateRowDoc.class, WechatCustomizePageCreateDupDoc.class})
	public Object data;
}
