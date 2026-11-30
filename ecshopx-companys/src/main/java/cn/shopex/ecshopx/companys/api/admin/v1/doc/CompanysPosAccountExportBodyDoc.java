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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出POS账号请求体（{@code @FlexibleBody Map}，**仅 body 通道**）。
 * 证据：{@code PosStoreAccountExportService.enqueue}（:50-68）：filters 非 null 时仅读
 * keyword/role/distributor_id/status 四键作异步导出过滤条件（原值透传 payload，可 null），
 * 其余键忽略。过滤语义与列表接口一致（csvRows → queryService.listAll）。
 */
@Schema(
		name = "CompanysPosAccountExportBody",
		description = "导出POS账号请求体（仅 4 个过滤键生效，均可选；其余键忽略；仅 body 通道）")
public class CompanysPosAccountExportBodyDoc {

	@Schema(description = "关键字过滤（可选；原值透传异步任务，语义同列表 keyword）", example = "张三")
	public Object keyword;

	@Schema(description = "角色过滤（可选；store_manager/supervisor/clerk，语义同列表 role）", example = "clerk")
	public Object role;

	@Schema(description = "门店过滤（可选；>0 整数或可解析字符串，语义同列表 distributor_id）", example = "10")
	public Object distributor_id;

	@Schema(description = "状态过滤（可选；enabled/disabled/resigned，语义同列表 status）", example = "enabled")
	public Object status;
}