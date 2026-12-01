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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；上传文件 multipart 请求体（{@code @RequestParam MultipartFile file} + query/form 字段）。
 * 证据：{@code UploadFileController.handleUploadFile} + {@code UploadFileService.handleUploadFile}：
 * file 缺失/空 → 400「上传文件内容必填」；超 multipart max-file-size → 400「上传文件大小超出限制」；
 * 各 handler.check 另有扩展名校验（如 purchase_goods 仅 xlsx：「活动商品信息上传只支持Excel文件格式(xlsx)」）。
 * file_type 必填（30 个注册处理器类型）；distributor_id 缺省 "0"（Activated 注入的选店属性优先；
 * parseDistributorId 非负 long，非法 → 400「distributor_id 格式错误」；employee_purchase 两类型改用 JWT distributor_id）；
 * should_queue 缺省 "1"（仅 "0" 为 false；local profile 强制 false）；relation_id 缺省 "0"
 * （employee_purchase 两类型必填 >0 → 400「关联id不能为空」；活动不存在 → 400「内购活动不存在」）。
 * 类级 badRequest=DINGO_400：以上 BadRequest 均 HTTP 200 + data.status_code=400。
 */
@Schema(
		name = "EspierUploadFileBody",
		description = "上传文件 multipart 请求体（file 文件 part 与 file_type 必填；distributor_id/should_queue/relation_id 可选）")
public class EspierUploadFileBodyDoc {

	@Schema(
			description = "上传文件（multipart 文件 part，必填；缺失/空 → 嵌入 400「上传文件内容必填」；"
					+ "超 multipart max-file-size → 「上传文件大小超出限制」；扩展名按 file_type 处理器校验，如 purchase_goods 仅 xlsx）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			type = "string",
			format = "binary")
	public String file;

	@Schema(
			description = "上传文件类型（必填；须为已注册上传处理器的 supportedFileType 之一，否则嵌入 400「不支持的 file_type: {t}」；"
					+ "purchase_goods/discount_goods/marketing_goods 走同步解析形态，其余落上传记录异步/内联处理）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "normal_goods",
			allowableValues = {
				"adapay_tradedata", "community_chief", "discount_goods", "distributor_info",
				"employee_purchase_activity_items", "employee_purchase_activity_items_sort",
				"employee_purchase_employees", "limit_sale_item", "marketing_goods", "member_consume",
				"member_info", "member_update", "normal_epidemic_goods", "normal_goods",
				"normal_goods_profit", "normal_goods_store", "normal_goods_tag", "normal_orders",
				"normal_orders_cancel", "normal_pointsmall_goods", "normal_pointsmall_goods_store",
				"pos_store_account", "purchase_goods", "search_synonym", "selform_registration_record",
				"supplier_goods", "update_distribution_item", "upload_distributor_white",
				"upload_tb_items", "whitelist_create"})
	public String file_type;

	@Schema(
			description = "门店 ID（可选，缺省 \"0\"；Activated 注入的选店属性优先于本参数；须为非负 long（允许 + 前缀，禁小数/科学计数），"
					+ "否则嵌入 400「distributor_id 格式错误」；employee_purchase 两类型忽略本参数、改用 JWT distributor_id）",
			example = "0")
	public String distributor_id;

	@Schema(
			description = "是否排队异步处理（可选，缺省 \"1\"；仅 \"0\" 为 false，其余值均 true；local profile 强制 false）。"
					+ "true → 提交后置异步任务；false → 内联异步执行",
			example = "1")
	public String should_queue;

	@Schema(
			description = "关联 ID（可选，缺省 \"0\"；非数字按 0；employee_purchase_activity_items/_sort 必填 >0，"
					+ "否则嵌入 400「关联id不能为空」；内购活动不存在 → 「内购活动不存在」）",
			example = "0")
	public String relation_id;
}