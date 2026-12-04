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
 * 仅 OpenAPI 文档；微信模板编辑成功信封（标准 ApiResult）。
 * 副作用：UPDATE wxapp_template 行 + 重查返回；无 Redis 写（domain 仅存 DB 列）。
 * @Activated(routeAlias="wechat.wxappTemplate.wxapp")；PUT 触发类级 @ShopLog；类级 DINGO/DINGO_422；produces=application/json。
 */
@Schema(name = "WechatWxappTemplateWxappSuccessEnvelope")
public class WechatWxappTemplateWxappSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后模板行（恒 13 键）")
	public WechatWxappTemplateWxappDataDoc data;
}
