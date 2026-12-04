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
 * 仅 OpenAPI 文档；多客服回复设置成功 data（恒 1 键 isOpenKfReply，**回显入参原值**：null → 字符串「false」，其余原样 Boolean/String/数字）。
 */
@Schema(name = "WechatOpenKfReplySetData")
public class WechatOpenKfReplySetDataDoc {

	@Schema(description = "回显入参（null → 「false」；其余原值）", example = "true")
	public Object isOpenKfReply;
}
