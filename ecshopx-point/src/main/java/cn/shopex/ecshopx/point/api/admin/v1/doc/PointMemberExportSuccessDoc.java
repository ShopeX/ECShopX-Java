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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出用户积分列表成功响应（**裸 JSON {data:{status:true}}，非 ApiResult 信封**，
 * PointMemberController.exportData:136）。
 * 前置：本地 point_member_log count>0（否则 Resource「导出有误,暂无数据导出」→ HTTP 200 嵌入 422；
 * **count 恒查本地**，DM 集成公司也按本地流水计数）。
 * should_queue：缺省 true → **ASYNC Redis slow 队列** EXPORT_FILE_JOB_MEMBER_POINT_LOGS；
 * 显式非真值（空白/false/0/其他）→ **当前线程同步 CSV 导出**（无 local profile 分支）。
 * datapass_block：operator_type=admin/staff → true（导出脱敏上下文）；supplier 会话按 operator 查表识别 supplier_id。
 * page/pageSize 声明但**导出编排不消费**（全量分批）。GET 不触发 @ShopLog。@Activated(routeAlias="point.member.list.export")。
 */
@Schema(name = "PointMemberExportSuccess")
public class PointMemberExportSuccessDoc {

	@Schema(description = "导出受理结果（恒 1 键）")
	public PointMemberExportDataDoc data;

	@Schema(name = "PointMemberExportData")
	public static class PointMemberExportDataDoc {

		@Schema(description = "固定布尔 true（入队或同步导出已受理；**裸 JSON，无 code/msg 信封**）", example = "true")
		public Boolean status;
	}
}