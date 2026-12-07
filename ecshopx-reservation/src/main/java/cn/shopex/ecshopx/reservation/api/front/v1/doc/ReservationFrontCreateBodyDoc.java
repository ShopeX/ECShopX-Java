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

package cn.shopex.ecshopx.reservation.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户提交预约数据请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**双通道合并按 Content-Type 分叉**（{@code mergeInputLikeFlexibleResolver}）：
 * <ul>
 *   <li>Content-Type 含 {@code application/json} → {@code toObjectMap(request)}（query/form）后 {@code putAll(body)}，
 *       **body 覆盖同名 query**；</li>
 *   <li>其他 Content-Type → **只用 body**（由 FlexibleBody 解析 form/multipart 得到），**query 完全不参与**。</li>
 * </ul>
 *
 * <p>**只读下列 11 个键**（camelCase）；其余键透传进 input 但无人消费。
 * 身份类字段（user_id / mobile / user_name / sex / open_id / wxapp_appid / company_id）
 * **一律取自 x-wxapp-session 解析出的 auth，入参伪造无效**。
 *
 * <p>服务端固定写入：{@code num=1}、{@code status="success"}。
 */
@Schema(
		name = "ReservationFrontCreateBody",
		description = "提交预约请求体（11 个可读键；JSON CT 下 body 覆盖 query，非 JSON CT 只用 body）")
public class ReservationFrontCreateBodyDoc {

	@Schema(
			description = "门店 ID（**必填**；空白 → 嵌入 422「门店必选」；非数字 → 真实 500）",
			example = "12",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object shopId;

	@Schema(
			description = "开始时段（**必填**；空白 → 嵌入 422「时段必选」；"
					+ "格式须为 H:mm / HH:mm / H:m / HH:m，否则嵌入 422「时段必选」）",
			example = "09:00",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object beginTime;

	@Schema(
			description = "预约日期（**必填**；空白 → 嵌入 422「日期必填」）。"
					+ "**两种格式**：ISO 日期 yyyy-MM-dd，或 Unix 秒时间戳（按系统时区换算为日期）；都解析失败 → 422「日期必填」",
			example = "2026-12-10",
			requiredMode = Schema.RequiredMode.REQUIRED)
	public Object dateDay;

	@Schema(description = "门店名称（可选；仅当键存在时写入记录，null → 空串）", example = "示例门店")
	public Object shopName;

	@Schema(
			description = "资源等级 ID（可选；**键存在且非空白才写入**；非数字 → 真实 500）",
			example = "3")
	public Object resourceLevelId;

	@Schema(description = "资源等级名（可选；键存在即写入，null → 空串）", example = "高级理疗师")
	public Object resourceLevelName;

	@Schema(
			description = "预约项目标签 ID（**恒写入 postData**，缺失为 null）。"
					+ "**与 rightsId 同时存在时**才走权益校验分支（reservation_mode=1）",
			example = "1")
	public Object labelId;

	@Schema(description = "标签名（可选；键存在即写入，null → 空串）", example = "示例标签")
	public Object labelName;

	@Schema(
			description = "权益 ID（**恒写入 postData**，缺失为 null）。"
					+ "reservation_mode=1 且 labelId 键也存在时**必须为正整数**，否则嵌入 422「代客预约时,预约项目必填」",
			example = "501")
	public Object rightsId;

	@Schema(description = "权益名称（可选；键存在即写入，null → 空串）", example = "理疗次卡")
	public Object rightsName;

	@Schema(description = "结束时段（可选；**键存在、非 null 且非空白才写入**）", example = "10:00")
	public Object endTime;
}