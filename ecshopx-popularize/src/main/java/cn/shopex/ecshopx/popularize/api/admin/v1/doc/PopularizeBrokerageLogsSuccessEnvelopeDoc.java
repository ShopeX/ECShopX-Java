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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取佣金记录成功信封（**标准 ApiResult**，BrokerageController.getBrokerageList:232）。
 * data 恒 2 键 total_count（Long）/list（行恒 19 键，见 PopularizeBrokerageLogRow）。
 * 过滤：company_id + user_id（非空白须 ^\d+$ 且 >0）+ is_close（非空白 → Boolean.valueOf("true".equals)，
 * **非 "true" 一律 false 过滤**）；**distributor_id 仅格式校验，dIds 过滤未应用于查询**。
 * page/pageSize **必填**（缺失/非整数 → 422「分页参数错误」；pageSize 1-50 否则「每页最多查询50条数据」）。
 * 排序 created DESC。方法级 DINGO_422 → 失败嵌入 422；DINGO_FIXED → @Activated 失败固定 422 无 code。
 * 副作用：无（只读 brokerage）；GET 不触发 @ShopLog。@Activated(routeAlias="popularize.brokerage.logs")。
 */
@Schema(name = "PopularizeBrokerageLogsSuccessEnvelope")
public class PopularizeBrokerageLogsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public PopularizeBrokerageLogsDataDoc data;

	@Schema(name = "PopularizeBrokerageLogsData")
	public static class PopularizeBrokerageLogsDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "佣金记录行数组（每行恒 19 键；无数据 []）")
		public List<PopularizeBrokerageLogRowDoc> list;
	}
}