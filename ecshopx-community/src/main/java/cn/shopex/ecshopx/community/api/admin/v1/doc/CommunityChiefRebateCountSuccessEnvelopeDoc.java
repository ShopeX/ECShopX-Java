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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；团长业绩列表成功信封，对应
 * {@code CommunityChiefCashWithdrawalController.getChiefRebateCount}：
 * data={total_count,list}；list 非空时行=CommunityChiefListRowDto 27 键（Jackson SnakeCase）
 * + 5 佣金聚合装饰键 = 32 键（**空页直接返回 DTO 序列化 27 键形态或 []**）；created_at 倒序。
 */
@Schema(name = "CommunityChiefRebateCountSuccessEnvelope")
public class CommunityChiefRebateCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（total_count + list 两键）")
	public CommunityChiefRebateCountDataDoc data;

	@Schema(name = "CommunityChiefRebateCountData")
	public static class CommunityChiefRebateCountDataDoc {

		@Schema(description = "匹配总数（全量计数）", example = "1")
		public Integer total_count;

		@ArraySchema(
				schema = @Schema(implementation = CommunityChiefRebateRowDoc.class),
				arraySchema = @Schema(description = "团长业绩行（32 键=27 团长键+5 佣金聚合；created_at 倒序；无匹配 []）"))
		public List<CommunityChiefRebateRowDoc> list;
	}

	@Schema(name = "CommunityChiefRebateRow", description = "团长业绩行（27 团长键 + 5 佣金聚合键）")
	public static class CommunityChiefRebateRowDoc {

		@Schema(description = "团长 id", nullable = true, example = "5")
		public Long chief_id;

		@Schema(description = "公司 id", nullable = true, example = "1")
		public Long company_id;

		@Schema(description = "团长名称", nullable = true, example = "张三")
		public String chief_name;

		@Schema(description = "团长头像 URL", nullable = true)
		public String chief_avatar;

		@Schema(description = "团长手机号（明文，无遮罩）", nullable = true, example = "13800138000")
		public String chief_mobile;

		@Schema(description = "团长简介", nullable = true)
		public String chief_desc;

		@Schema(description = "团长详细介绍", nullable = true)
		public String chief_intro;

		@Schema(description = "省", nullable = true)
		public String province;

		@Schema(description = "市", nullable = true)
		public String city;

		@Schema(description = "区", nullable = true)
		public String area;

		@Schema(description = "地区编号集合（JSON 字符串原样）", nullable = true)
		public String regions_id;

		@Schema(description = "地区名称集合（JSON 字符串原样）", nullable = true)
		public String regions;

		@Schema(description = "具体地址", nullable = true)
		public String address;

		@Schema(description = "地图纬度（源注释）", nullable = true)
		public String lng;

		@Schema(description = "地图经度（源注释）", nullable = true)
		public String lat;

		@Schema(description = "会员 id", nullable = true, example = "5")
		public Long user_id;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Long created_at;

		@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
		public Long updated_at;

		@Schema(description = "提现支付宝姓名", nullable = true)
		public String alipay_name;

		@Schema(description = "提现支付宝账号", nullable = true)
		public String alipay_account;

		@Schema(description = "银行名称", nullable = true)
		public String bank_name;

		@Schema(description = "提现银行卡号", nullable = true)
		public String bankcard_no;

		@Schema(description = "申请时间（申请单 created_at）", nullable = true, example = "1700000000")
		public Long apply_time;

		@Schema(description = "审批时间（绑定 bound_time）", nullable = true, example = "1700000000")
		public Long approve_time;

		@Schema(description = "店铺 id（绑定行；0 平台）", nullable = true, example = "0")
		public Long distributor_id;

		@Schema(description = "来源派生：有申请=1 无=0", nullable = true, example = "1")
		public Integer source;

		@Schema(description = "申请附加数据（原样字符串）", nullable = true)
		public String extra_data;

		// ── 佣金聚合装饰（buildChiefRebateAggregateByChiefIds；查无聚合全 0）──

		@Schema(description = "可提佣金（分）=已过售后关闭期佣金−已提(success)−冻结(apply)，可为负", example = "400")
		public Long cash_withdrawal_rebate;

		@Schema(description = "已提佣金（分；status=success 提现合计）", example = "500")
		public Long payed_rebate;

		@Schema(description = "冻结佣金（分；status=apply 提现合计）", example = "100")
		public Long freeze_cash_withdrawal_rebate;

		@Schema(description = "未过售后期佣金（分）=佣金总额−已过期佣金", example = "200")
		public Long no_close_rebate;

		@Schema(description = "佣金总额（分；已支付未取消社区团订单 Σ FLOOR((total_fee−refund_fee)×rebate_ratio/100)）", example = "1000")
		public Long rebate_total;
	}
}