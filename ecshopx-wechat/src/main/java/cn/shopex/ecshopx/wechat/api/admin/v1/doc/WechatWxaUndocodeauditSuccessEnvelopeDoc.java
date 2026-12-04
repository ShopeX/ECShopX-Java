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
 * 仅 OpenAPI 文档；审核撤回成功信封（标准 ApiResult）。
 * 副作用：**GET 触发微信审核撤回**（undocodeaudit，写操作走 GET，代码原样）；errcode=0 → weapp 行回写 audit_status=0+release_status=1（无行不写）。
 * @Activated(routeAlias="wechat.wxa.undocodeaudit")；方法级 DINGO/DINGO_422；produces=application/json。
 */
@Schema(name = "WechatWxaUndocodeauditSuccessEnvelope")
public class WechatWxaUndocodeauditSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键 message=null）")
	public WechatWxaUndocodeauditDataDoc data;
}
