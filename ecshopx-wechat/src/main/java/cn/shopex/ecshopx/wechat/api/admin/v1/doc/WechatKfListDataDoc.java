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
 * 仅 OpenAPI 文档；客服列表 data（恒 1 键 list）。来源微信 getkflist（第三方只读）；kf_list 非数组/无对象元素 → []。
 */
@Schema(name = "WechatKfListData")
public class WechatKfListDataDoc {

	@Schema(description = "客服行数组（微信透传 + 条件 is_online）")
	public java.util.List<WechatKfListRowDoc> list;
}
