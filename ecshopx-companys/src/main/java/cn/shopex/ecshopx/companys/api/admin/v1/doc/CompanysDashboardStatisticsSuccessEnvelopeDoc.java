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
 * 仅 OpenAPI 文档；获取商城订单统计信息成功信封，对应
 * {@code ApiResult.ok(CompanysDashboardStatisticsService.getDataList(...))}，**三分支**：
 * is_app truthy → {today_data(7 键含 real_deposit), apis(5 键)}；
 * operator_type=merchant → {today_data(6 键), yesterday_data(6 键), notice_data(3 键)}；
 * 默认 → {today_data(7), yesterday_data(7), notice_data(7), member_data(7 个 yyyyMMdd 日期键 × 3 键)}。
 * 日期基准 Asia/Shanghai。
 */
@Schema(name = "CompanysDashboardStatisticsSuccessEnvelope")
public class CompanysDashboardStatisticsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "统计结果（分支键集见各字段说明）")
	public CompanysDashboardStatisticsDataDoc data;

	@Schema(name = "CompanysDashboardStatisticsData")
	public static class CompanysDashboardStatisticsDataDoc {

		@Schema(
				description = "今日统计（恒有；app/默认分支 7 键含 real_deposit；merchant 分支 6 键无 real_deposit，"
						+ "按 JWT merchant_id 前缀统计）")
		public CompanysDashboardDayDataDoc today_data;

		@Schema(description = "昨日统计（merchant/默认分支才有；键集同 today_data 对应分支）")
		public CompanysDashboardDayDataDoc yesterday_data;

		@Schema(
				description = "提醒统计（merchant 分支 3 键：wait_delivery_count/aftersales_count/refund_errorlogs_count；"
						+ "默认分支 7 键同 GET /getNoticeStatistics；app 分支无此键）")
		public CompanysDashboardNoticeDataDoc notice_data;

		@Schema(
				description = "会员统计（**仅默认分支**：键=近 7 天 yyyyMMdd 日期字符串升序（6 历史日+今日，运行时决定），"
						+ "值=3 键槽位；历史日读 statistics 表 member 行，今日读 Redis SCARD）",
				example =
						"{\"20231109\":{\"newAddMember\":2,\"vipMember\":1,\"svipMember\":0},"
								+ "\"20231115\":{\"newAddMember\":5,\"vipMember\":2,\"svipMember\":1}}")
		public Object member_data;

		@Schema(description = "App 菜单权限开关（**仅 is_app 分支**：5 键 0/1，按操作员角色菜单别名判定）")
		public CompanysDashboardApisDoc apis;
	}

	/** 证据：{@code OrderPayStatisticsRedisReader.getStatistics/getMerchantStatistics}（6 键）+ real_deposit（deposit Redis）。 */
	@Schema(name = "CompanysDashboardDayData", description = "单日订单统计（6 键 + 条件 real_deposit）")
	public static class CompanysDashboardDayDataDoc {

		@Schema(description = "实付金额（分；normal+service 两类 OrderPayStatistics hash 累加；shop_id 传入时按店前缀）", example = "128800")
		public Long real_payed_fee;

		@Schema(description = "实付订单数", example = "12")
		public Long real_payed_orders;

		@Schema(description = "退款金额（分）", example = "3000")
		public Long real_refunded_fee;

		@Schema(description = "售后单数", example = "2")
		public Long real_aftersale_count;

		@Schema(description = "支付会员数（orderPayUser 集合 SCARD）", example = "8")
		public Long real_payed_members;

		@Schema(description = "客单价（实付金额/支付会员数整除；会员 0 时 0）", example = "16100")
		public Long real_atv;

		@Schema(
				description = "今日储值充值总额（**条件键**：app/默认分支才有；deposit Redis dayRechargeTotal{yyyy-MM-dd} hash 公司字段；merchant 分支无）",
				example = "50000")
		public Long real_deposit;
	}

	/** 证据：{@code CompanysNoticeStatisticsService.fillAdminNoticeCounts}（7 键）/ buildMerchantNoticeData（3 键子集）。 */
	@Schema(name = "CompanysDashboardNoticeData", description = "提醒统计（默认 7 键；merchant 分支仅 3 键）")
	public static class CompanysDashboardNoticeDataDoc {

		@Schema(description = "待发货订单数", example = "12")
		public Integer wait_delivery_count;

		@Schema(description = "库存预警文案（默认分支才有）", example = "3 (自营) / 8 (全部)  ")
		public String warning_goods_count;

		@Schema(description = "自营低库存商品数（默认分支才有）", example = "3")
		public Integer warning_goods_count_plat;

		@Schema(description = "进行中秒杀数（默认分支才有）", example = "2")
		public Integer started_seckill_count;

		@Schema(description = "进行中拼团数（默认分支才有；键名拼写 gtoups）", example = "1")
		public Integer started_gtoups_count;

		@Schema(description = "待处理售后数", example = "4")
		public Integer aftersales_count;

		@Schema(description = "未重提交退款异常数", example = "0")
		public Integer refund_errorlogs_count;
	}

	/** 证据：{@code CompanysDashboardStatisticsService.getDataList} is_app 分支（5 键 0/1）。 */
	@Schema(name = "CompanysDashboardApis", description = "App 菜单权限开关（5 键，0 无权限 / 1 有权限）")
	public static class CompanysDashboardApisDoc {

		@Schema(description = "订单菜单（别名含 order.list.get 时 1）", example = "1")
		public Integer order;

		@Schema(description = "售后菜单（aftersales.list）", example = "1")
		public Integer aftersales;

		@Schema(description = "自提订单菜单（随 order.list.get 同置 1）", example = "1")
		public Integer order_ziti;

		@Schema(description = "商品菜单（goods.items.lists）", example = "0")
		public Integer items;

		@Schema(description = "会员菜单（member.list）", example = "1")
		public Integer users;
	}

	/** 证据：{@code CompanysMemberStatisticsService.getMemberStatistics} 槽位（3 键；member_data 日期键的值形态）。 */
	@Schema(name = "CompanysDashboardMemberSlot", description = "会员统计单日槽位（member_data 各日期键的值，3 键）")
	public static class CompanysDashboardMemberSlotDoc {

		@Schema(description = "新增会员数（历史日 statistics 表 newAddMember/add_user；今日 Redis Member:{id}:{yyyyMMdd} SCARD）", example = "5")
		public Integer newAddMember;

		@Schema(description = "VIP 会员数（vipMember/vip_user；今日 MemberCard:{id}:vip:{yyyyMMdd}）", example = "2")
		public Integer vipMember;

		@Schema(description = "SVIP 会员数（svipMember/svip_user；今日 MemberCard:{id}:svip:{yyyyMMdd}）", example = "1")
		public Integer svipMember;
	}
}