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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置活动是否共享库存请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ActivityController.seIfShareStore}（:1373-1383）→ {@code mergeInputLikeFlexibleResolver}（query + body，body 覆盖）→
 * {@code ActivityCreateService.seIfShareStore}（:812-854）读 activity_id（必填，非数字 → 成功 status:0）、
 * {@code parseIfShareStore01}（:1163-1213，if_share_store 必填，bool/0/1/"true"/"false"）。
 * company_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query 与 body 等价，body 优先。
 */
@Schema(
		name = "ActivityIfShareStoreBody",
		description = "设置活动是否共享库存请求体（activity_id、if_share_store 均必填；query 与 body 同名键 body 优先）")
public class ActivityIfShareStoreBodyDoc {

	@Schema(
			description = "活动 ID（必填；接受字符串或数字；缺失/空白 → 422「活动ID必填」；**非数字不报错**，直接成功 data.status=0）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object activity_id;

	@Schema(
			description = "是否共享库存（必填；boolean true/false、数字 0/1、字符串 \"0\"/\"1\"/\"true\"/\"false\"（忽略大小写）；"
					+ "缺失/空/其它值 → 422「请选择是否共享库存」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object if_share_store;
}