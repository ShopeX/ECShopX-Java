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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 内购购物车选中态请求体（@FlexibleBody Map；query/form 同名键合并，JSON 时 body 优先）。
 * 控制器读键：cart_id/enterprise_id/activity_id/is_checked；company_id/user_id 取 JWT。
 * **本端点 is_checked 缺省 false**（与加购/改数缺省 true 不同）；行不存在或状态已一致 → status=0 不报错；不做活动/商品校验。
 */
@Schema(name = "EmployeeCartCheckStatusBody", description = "选中态请求（4 键）")
public class EmployeeCartCheckStatusBodyDoc {

	@Schema(description = "购物车行 id（必填正 Long；缺失/非法/≤0 → 嵌入 422 购物车ID必填）", example = "1001")
	public Long cart_id;

	@Schema(description = "企业 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 企业ID必填）", example = "2")
	public Long enterprise_id;

	@Schema(description = "活动 id（必填正 Long；缺失/非数字/≤0 → 嵌入 422 活动ID必填）", example = "5")
	public Long activity_id;

	@Schema(description = "目标选中态（缺省 false；false/0/空串 → false，其余含非法串 → true）", example = "true")
	public Object is_checked;
}
