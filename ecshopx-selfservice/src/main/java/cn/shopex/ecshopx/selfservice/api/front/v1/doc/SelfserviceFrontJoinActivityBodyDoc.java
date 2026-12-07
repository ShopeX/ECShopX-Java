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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；参加活动请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则：query 非 0 优先**（{@code coalesceLong}）——
 * query 参数为 0（含缺省）时才取 body 同名键；body 值取前导数字，非数字 → 0。
 *
 * <p>**读取 activity_id / record_id / distributor_id 三键**；
 * 其中 **record_id &gt;0 会被拒绝**（本入口不支持修改，须走表单提交入口）。
 * body 另可读 {@code country_code} 作为文案语言兜底。
 */
@Schema(
		name = "SelfserviceFrontJoinActivityBody",
		description = "参加活动请求体（activity_id/record_id/distributor_id；**query 非 0 时优先**）")
public class SelfserviceFrontJoinActivityBodyDoc {

	@Schema(
			description = "报名活动 ID（**必填语义**；query 非 0 优先，否则取本键前导数字）；为 0 → 嵌入 422「请指定报名活动」",
			example = "12")
	public Object activity_id;

	@Schema(
			description = "报名记录 ID（**本入口必须为 0/缺省**；>0 → 嵌入 422「活动报名不允许修改」）",
			example = "0")
	public Object record_id;

	@Schema(description = "门店 ID（可选；query 非 0 优先；用于店铺范围校验与记录归属）", example = "0")
	public Object distributor_id;

	@Schema(description = "文案语言（可选；**query country_code 优先**，都无则取公司默认语言）", example = "zh-CN")
	public Object country_code;
}