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
 * 仅 OpenAPI 文档；复制页面成功信封（标准 ApiResult）。data=新页面 11 键行（键表同创建 WechatCustomizePageCreateRowDoc；**is_open 恒 0**，page_type null→normal，regionauth_id null→0）。
 * 副作用：INSERT weapp_customize_page 副本 + 逐条复制 weapp_setting（custom_{源id} → custom_{新id}，params 解码重编码并改写内部 id）。
 * **无 @Activated**；类级 @AdminAuth+@ShopLog；produces=application/json。
 */
@Schema(name = "WechatCustomizePageCopySuccessEnvelope")
public class WechatCustomizePageCopySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新页面行（11 键，is_open 恒 0）")
	public WechatCustomizePageCreateRowDoc data;
}
