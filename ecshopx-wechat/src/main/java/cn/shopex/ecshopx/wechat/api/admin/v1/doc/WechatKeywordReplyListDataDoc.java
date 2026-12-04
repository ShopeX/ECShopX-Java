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
 * 仅 OpenAPI 文档；关键字回复列表 data（恒 1 键 list）。来源 Redis HGETALL autoreply:{sha1(appid+keyword_autoreply_info)}；
 * 空白/非法 JSON 条目跳过；无条目 → []。
 */
@Schema(name = "WechatKeywordReplyListData")
public class WechatKeywordReplyListDataDoc {

	@Schema(description = "规则行数组（每行恒 6 键）")
	public java.util.List<WechatKeywordReplyListRowDoc> list;
}
