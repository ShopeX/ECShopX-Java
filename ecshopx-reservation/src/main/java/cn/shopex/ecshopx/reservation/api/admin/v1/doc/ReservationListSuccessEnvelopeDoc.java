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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；查看预约记录成功信封（标准 ApiResult，ReservationListQueryService.getReservationList）。
 * data 恒 2 键 list/total_count。list 三形态：①预约模式=1 → 资源位行数组（11/13 键，本页 page/pageSize）；
 * ②无资源位行（模式≠1 或资源位空）→ 预约记录行数组（22 键，**固定前 100 条**，page/pageSize 不作用于记录）；③均空 → []。
 * total_count 对应形态计数（空态 Integer 0）。查询条件：company + shopId（null → IS NULL）+ agreementDate（dateDay 归一日 0 点秒）+ 记录 status IN 4 值。
 * 副作用：写操作员日志（shopOperatorLogsWrite.addLogs，失败忽略）。GET 触发显式日志（类无 @ShopLog）。@Activated(routeAlias="reservation.get.list")。
 */
@Schema(name = "ReservationListSuccessEnvelope")
public class ReservationListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public ReservationListDataDoc data;

	@Schema(name = "ReservationListData")
	public static class ReservationListDataDoc {

		@io.swagger.v3.oas.annotations.media.ArraySchema(
				arraySchema = @Schema(description = "资源位行数组（模式=1）或预约记录行数组（无资源位）或 []"),
				schema = @Schema(oneOf = {ReservationListResourceRowDoc.class, ReservationListRecordRowDoc.class}))
		public java.util.List<Object> list;

		@Schema(description = "总条数（对应 list 形态的 COUNT；空态 0）", example = "1")
		public Long total_count;
	}
}
