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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；报名提交请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则：query 非 0 优先**（{@code coalesceLong}）——
 * query 的 activity_id/record_id/distributor_id 为 0（含缺省）时才取 body 同名键（取前导数字）。
 *
 * <p>**表单内容双通道，且 query 优先**：{@code resolveFormdataContent} 先读
 * {@code request.getParameter("formdata[content]")}（query 或 form 皆可，非空白即用），
 * 否则取 {@code body.formdata.content}。**JSON 请求下 form 通道不可用**，只能走 body。
 *
 * <p>formdata.content 可为**卡片数组**或**其 JSON 字符串**；非数组/元素非对象 → 422「报名数据格式错误」，
 * null/空白 → 422「报名数据不能为空」。卡片内 formdata 必须为数组，行内 is_required 为字符串 "true"
 * 且答案为空时报「{字段}必填」或「{卡片}下的{字段}必填」；field_name=mobile 的答案须匹配中国手机号。
 *
 * <p>与 joinActivity 的差异：**本入口允许 record_id &gt;0（修改自己的 pending/rejected 记录）**，
 * 且**不校验 temp_id**（配置了表单的活动正是走本入口）。
 */
@Schema(
		name = "SelfserviceFrontRegistrationSubmitBody",
		description = "报名提交请求体（activity_id/record_id/distributor_id/formdata.content/country_code）")
public class SelfserviceFrontRegistrationSubmitBodyDoc {

	@Schema(
			description = "报名活动 ID（**必填语义**；query 非 0 优先，否则取本键前导数字）；为 0 → 嵌入 422「请指定报名活动」",
			example = "12")
	public Object activity_id;

	@Schema(
			description = "报名记录 ID（可选；query 非 0 优先）；**>0 表示修改**：非本人记录 → 422「只能修改自己的报名信息」，"
					+ "状态不属 pending/rejected → 422「当前报名状态不能修改」；=0 为新建（走重复报名与名额校验）",
			example = "0")
	public Object record_id;

	@Schema(description = "门店 ID（可选；query 非 0 优先；>0 时校验活动关联店铺含 0 或该门店）", example = "0")
	public Object distributor_id;

	@Schema(description = "表单内容包装（**服务端只读其 content 键**；query/form 的 formdata[content] 优先）")
	public SelfserviceFrontRegistrationSubmitFormdataDoc formdata;

	@Schema(description = "文案语言（可选；**query country_code 优先**，都无则取公司默认语言）", example = "zh-CN")
	public Object country_code;

	@Schema(name = "SelfserviceFrontRegistrationSubmitFormdata", description = "表单内容包装（只读 content）")
	public static class SelfserviceFrontRegistrationSubmitFormdataDoc {

		@Schema(
				description = "报名卡片数组，或该数组的 JSON 字符串（两者等价；"
						+ "非数组/元素非对象 → 422「报名数据格式错误」；null/空白 → 422「报名数据不能为空」）",
				oneOf = {SelfserviceFrontRegistrationContentCardDoc[].class, String.class})
		public Object content;
	}

}
