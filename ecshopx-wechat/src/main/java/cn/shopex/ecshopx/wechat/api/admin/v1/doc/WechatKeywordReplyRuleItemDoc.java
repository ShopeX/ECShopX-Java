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
 * 仅 OpenAPI 文档；关键字规则元素（写入侧已证键 keyword/reply_mode；读取 shallowCopy 透传其余键）。
 */
@Schema(name = "WechatKeywordReplyRuleItem")
public class WechatKeywordReplyRuleItemDoc {

	@Schema(description = "关键字（写入必填非空）", example = "优惠")
	public String keyword;

	@Schema(description = "匹配模式（写入仅 equal/contain）", example = "contain")
	public String reply_mode;
}
