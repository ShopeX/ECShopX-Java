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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改商品排序编号请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityItemsController.updateItemSort} →
 * {@code CommunityItemsCreateService.updateSortByFilter}。解析规则与起送量接口一致（键名 sort）。
 */
@Schema(
		name = "CommunityItemSortBody",
		description =
				"修改排序请求体（3 个被读取键；goods_id/sort 必填；JSON 时同名 query 与 body 等价、body 优先）")
public class CommunityItemSortBodyDoc {

	@Schema(
			description =
					"商品 id（单值数字/数字字符串、数组或**逗号分隔字符串**；仅保留 >0 整数，非法元素静默剔除；"
							+ "结果为空报 The given data was invalid. + errors.goods_id=[validation.required]"
							+ "（HTTP 200+422）；批量更新命中行，查无幂等成功）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[1001,1002]")
	public Object goods_id;

	@Schema(
			description =
					"排序编号（键必须出现且非 null/空白/空数组，否则 errors.sort=[validation.required]；"
							+ "宽松数值解析（数组取首元素）：非数字/非有限值按 0；>0 向下取整；≤0 归 0；"
							+ "超 int 范围报 errors.sort=[validation.numeric]（均 HTTP 200+422）；写 community_items.sort）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "5")
	public Object sort;

	@Schema(
			description =
					"店铺 id（仅 distributor JWT 生效：query → Activated 属性 → JWT distributor_id 依次兜底，"
							+ "宽松解析缺省 0；非 distributor 恒 0 平台商品池）",
			example = "12")
	public Object distributor_id;
}