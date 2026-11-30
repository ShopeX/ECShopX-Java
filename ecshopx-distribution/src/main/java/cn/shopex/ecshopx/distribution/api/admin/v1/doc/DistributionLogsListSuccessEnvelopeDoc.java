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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；佣金记录列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributeLogsController:88）。data 恒 2 键 total_count（**Integer**）+ list
 * （{@code DistributeLogsListCoreService.buildList}:44-74，create_time 倒序）。
 * 行恒 19 键（{@code DistributeLogsColumnNamesDataMapper.toRow}:47-69）；plan_close_date 为 plan_close_time
 * 按 Accept-Language 语言环境格式化的字符串（日期 + 小时+1 + 后缀）。
 */
@Schema(name = "DistributionLogsListSuccessEnvelope")
public class DistributionLogsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public DistributionLogsListDataDoc data;

	@Schema(name = "DistributionLogsListData")
	public static class DistributionLogsListDataDoc {

		@Schema(description = "总条数（**Integer**）", example = "1")
		public Integer total_count;

		@Schema(description = "佣金记录行（create_time 倒序；行恒 19 键）")
		public List<DistributionLogsListRowDoc> list;
	}

	@Schema(name = "DistributionLogsListRow", description = "佣金记录行（恒 19 键）")
	public static class DistributionLogsListRowDoc {

		@Schema(description = "记录 id", example = "1")
		public Long id;

		@Schema(description = "分销员 id", example = "1")
		public Long distributor_id;

		@Schema(description = "订单 id（可 null）", example = "1")
		public Long order_id;

		@Schema(description = "商品 id（可 null）", example = "1")
		public Long item_id;

		@Schema(description = "手机号（可 null）")
		public String mobile;

		@Schema(description = "商品名（可 null）")
		public String item_name;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "分销员手机号（可 null）")
		public String distributor_mobile;

		@Schema(description = "用户 id（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "图片（可 null）")
		public String pic;

		@Schema(description = "数量（可 null）", example = "1")
		public Integer num;

		@Schema(description = "佣金（缺省 0）", example = "0")
		public Integer rebate;

		@Schema(description = "总佣金（缺省 0）", example = "0")
		public Integer total_rebate;

		@Schema(description = "是否结算（缺省 false）", example = "false")
		public Boolean is_close;

		@Schema(description = "计划结算时间（Unix 秒，可 null）", example = "1700000000")
		public Integer plan_close_time;

		@Schema(description = "计划结算日期（按语言环境格式化字符串：日期 + 小时+1 + 后缀）", example = "2026年11月29日9时")
		public String plan_close_date;

		@Schema(description = "门店 id（缺省 0）", example = "0")
		public Long shop_id;

		@Schema(description = "创建时间（Unix 秒，可 null）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒，可 null）", example = "1700086400")
		public Integer update_time;
	}
}