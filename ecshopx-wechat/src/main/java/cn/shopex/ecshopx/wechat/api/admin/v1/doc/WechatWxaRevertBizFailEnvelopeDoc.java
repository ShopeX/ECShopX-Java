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
 * 仅 OpenAPI 文档；回退版本参数/微信业务失败信封（HTTP 仍 200）：
 * BadRequestException → 方法级 DINGO/DINGO_422 {"data":{message,status_code:422}}（无 code 键）。
 * 注意：微信传输层异常（WxErrorException 等）被 client catch-all 吞掉 → 成功信封 message=null，不走此形态。
 */
@Schema(name = "WechatWxaRevertBizFailEnvelope")
public class WechatWxaRevertBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public WechatWxaRevertBizFailDataDoc data;
}
