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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；任务佣金日志成功信封（标准 ApiResult，popularize front
 * BrokerageController.getTaskBrokerageList → PopularizeTaskBrokerageLogsListReadService.getTaskBrokerageList
 * + PopularizeH5TaskBrokerageLogsBuyerWechatEnrichService.attachBuyerUsernameAndAvatar）。
 *
 * <p>证据：data 恒 2 键 {total_count,list}。行 = {@code entityToListRow} 14 键
 * + promoter_mobile/buy_mobile（会员解密手机号）+ **列表非空时**追加 username/avatar（买家微信资料）。
 *
 * <p>**与任务佣金统计端点的差异**：本端点**没有 plan_date 缺省月末兜底**（不传即不加该过滤），
 * 且 time_start/time_end 解析失败时**控制器已先行 try/catch 降级为不加时间过滤**，
 * 因此服务内的「时间筛选格式错误」在本端点不可达。
 *
 * <p>脱敏：promoter_mobile/buy_mobile 为**解密明文，本端点无 @DataPass 不脱敏**；
 * username 为**解密后的微信昵称明文，不脱敏**；avatar 为头像 URL 原值。
 *
 * <p>副作用：无（只读 SELECT + 敏感字段解密）。
 */
@Schema(name = "PopularizeFrontTaskBrokerageLogsSuccessEnvelope")
public class PopularizeFrontTaskBrokerageLogsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "任务佣金日志分页（恒 2 键）")
	public PopularizeFrontTaskBrokerageLogsDataDoc data;

	@Schema(name = "PopularizeFrontTaskBrokerageLogsData")
	public static class PopularizeFrontTaskBrokerageLogsDataDoc {

		@Schema(description = "过滤后全量计数（DB count，分页前）", example = "2")
		public Long total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "任务佣金日志行（created DESC；无数据 → []）"),
				schema = @Schema(implementation = PopularizeFrontTaskBrokerageLogsRowDoc.class))
		public List<PopularizeFrontTaskBrokerageLogsRowDoc> list;
	}

	/** 行 16 基础键 + 2 条件键（列表非空时恒追加）。 */
	@Schema(name = "PopularizeFrontTaskBrokerageLogsRow", description = "任务佣金日志行（16 基础键 + username/avatar）")
	public static class PopularizeFrontTaskBrokerageLogsRowDoc {

		@Schema(description = "任务佣金日志 ID", example = "1")
		public Long id;

		@Schema(description = "商品 ID", example = "1001")
		public Long item_id;

		@Schema(description = "推广员会员 ID（= claims.user_id）", example = "102")
		public Long user_id;

		@Schema(description = "订单号（可 null）", example = "2026120712345678")
		public String order_id;

		@Schema(description = "买家会员 ID", example = "101")
		public Long buy_user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "商品名称（可 null）", example = "示例商品")
		public String item_name;

		@Schema(description = "商品规格描述（可 null）", example = "")
		public String item_spec_desc;

		@Schema(description = "价格（**分**）", example = "19900")
		public Integer price;

		@Schema(description = "销售数量", example = "1")
		public Integer num;

		@Schema(
				description = "任务状态（wait 待统计 / finish 已完成 / close 关闭；等值过滤 status 参数）",
				example = "finish",
				allowableValues = {"wait", "finish", "close"})
		public String status;

		@Schema(description = "计划结算日期（yyyy-MM-dd，月末）", example = "2026-12-31")
		public String plan_date;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(
				description = "推广员手机号（**解密明文，本端点无 @DataPass 不脱敏**；查无会员 → 空串）",
				example = "13800000000")
		public String promoter_mobile;

		@Schema(description = "买家手机号（**解密明文，不脱敏**；查无会员 → 空串）", example = "13900000000")
		public String buy_mobile;

		@Schema(
				description =
						"买家微信昵称（**条件键**：列表非空时追加；解密后明文，**不脱敏**；无 unionid 关联/微信资料 → 空串）",
				example = "微信昵称")
		public String username;

		@Schema(description = "买家微信头像（**条件键**，同上；URL 原值，无资料 → 空串）", example = "https://cdn.example.com/h.jpg")
		public String avatar;
	}
}