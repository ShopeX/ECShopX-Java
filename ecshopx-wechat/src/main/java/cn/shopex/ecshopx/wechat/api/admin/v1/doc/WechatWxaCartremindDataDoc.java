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
 * 仅 OpenAPI 文档；购物车提醒获取 data（is_open/remind_content 恒有 + 存储未知键透传）。
 * Redis HGET wxaCartremind:{companyId} 字段 {companyId}；缺失/空白/非法 JSON → {is_open:false,remind_content:""}。
 * is_open 归一化 Boolean（非0数字/「true」「1」「yes」（忽略大小写）→ true）；remind_content String.valueOf（null → 空串）。
 */
@Schema(name = "WechatWxaCartremindData")
public class WechatWxaCartremindDataDoc {

	@Schema(description = "是否开启（归一化 Boolean；缺省 false）", example = "true")
	public Boolean is_open;

	@Schema(description = "提醒内容（String 化；缺省空串）", example = "您的购物车还有商品未结算哦")
	public String remind_content;
}
