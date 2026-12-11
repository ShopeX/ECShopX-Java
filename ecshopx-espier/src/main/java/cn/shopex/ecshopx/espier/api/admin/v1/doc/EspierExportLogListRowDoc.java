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
 * 仅 OpenAPI 文档；文件导出记录列表行（list 元素，15 键）。
 * 证据：{@code ExportLogListService.toListRow}（:79-105）逐键写入；类型来自 {@code ExportLog} 域
 * （log_id/company_id/finish_time/distributor_id/operator_id/merchant_id/supplier_id 为 Long，created/updated 为 Integer，其余 String）；
 * finish_date 由 finish_time 按 Asia/Shanghai yyyy-MM-dd HH:mm:ss 格式化（finish_time 为 null → null）。
 */
@Schema(name = "EspierExportLogListRow")
public class EspierExportLogListRowDoc {

	@Schema(description = "导出日志主键 ID", example = "1")
	public Long log_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "导出文件名称（可空）", example = "items_20261201_1234.csv")
	public String file_name;

	@Schema(description = "导出文件下载路径（HTTPS 存储 URL 或本地存储相对路径；可空）", example = "export/csv/items_20261201_1234.csv")
	public String file_url;

	@Schema(description = "导出类型（如 member 会员导出 / order 订单导出 / right 权益导出 / items 商品导出 / bspay_withdraw 等；可空）", example = "items")
	public String export_type;

	@Schema(description = "处理文件状态（wait 等待处理 / processing 处理中 / finish 处理完成 / fail 失败）", example = "finish")
	public String handle_status;

	@Schema(description = "失败原因（可空）", example = "")
	public String error_msg;

	@Schema(description = "处理完成时间（Unix 秒；可空，未完成为 null）", example = "1700000000")
	public Long finish_time;

	@Schema(description = "处理完成时间格式化（Asia/Shanghai yyyy-MM-dd HH:mm:ss；finish_time 为 null → null）", example = "2023-11-15 06:13:20")
	public String finish_date;

	@Schema(description = "分销商 ID（缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "操作账号 ID（缺省 0）", example = "1")
	public Long operator_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；可空）", example = "1700000000")
	public Integer updated;

	@Schema(description = "商户 ID（缺省 0）", example = "0")
	public Long merchant_id;

	@Schema(description = "供应商 ID（缺省 0；operator_type=supplier 的导出记录为 operator_id）", example = "0")
	public Long supplier_id;
}