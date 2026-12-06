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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 删除收藏商品入参（front MembersController.deleteItemsFav，@FlexibleBody Map）。
 * **不走 merge**：is_empty body 键优先（null 也占用）→ query 回退；双缺/null → 422 validation.required；
 * **必须字符串 "true"/"false"（忽略大小写）**，Boolean/数字 → 422 validation.in。
 * is_empty=false 时 item_ids 必填，来源优先级：query item_ids[]（多值数组/单值）→ query item_ids（非空白）→
 * body item_ids（标量/数组）→ **item_ids[0..n] 索引键**（query 优先 body 补，TreeMap 索引升序；正则 ^item_ids\[(\d+)\]$）。
 * 叶子归一：数字/数字串 → Long；非数字串原样作 SQL 绑定参数（不命中不报错）；null/空白剔除；全空 → 422 validation.required_if。
 * company_id/user_id 取自拦截器属性/claims，body 传值无效。
 */
@Schema(name = "MembersFrontItemsFavDeleteBody", description = "删除收藏商品入参（is_empty 必填；false 时 item_ids 必填，支持索引键）")
public class MembersFrontItemsFavDeleteBodyDoc {

	@Schema(description = "是否清空全部收藏（必填；**字符串 true/false 忽略大小写**；Boolean/数字 → 422 validation.in；缺失/null → 422 validation.required；"
			+ "true → 删除当前用户全部收藏，忽略 item_ids）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
	public String is_empty;

	@Schema(description = "商品 SKU ID 集（is_empty=false 时必填；标量或数组；数字/数字串 → Long，非数字串原样等值/IN 绑定（不命中不报错）；"
			+ "缺失/全空 → 422 validation.required_if；query item_ids[]/item_ids 优先于本键；"
			+ "**亦支持索引键 item_ids[0..n]**（正则 ^item_ids\\[(\\d+)\\]$，索引升序合并、query 优先 body 补，仅主键缺失/空时读取；"
			+ "键名运行时决定，真实样例 {\"is_empty\":\"false\",\"item_ids[0]\":\"101\",\"item_ids[1]\":\"102\"}）",
			example = "[101,102]")
	public List<Object> item_ids;
}
