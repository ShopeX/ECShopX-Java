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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 会员详情成功信封（标准 ApiResult，front MembersController.getMemberInfo，@DataPass）。
 * 证据：{@code WxappMemberGetMemberInfoService.getMemberInfo}——**键集随登录态/会员命中分支**：
 * 匿名（claims.user_id 缺/≤0）→ 无 memberInfo/salesPersonList/deliveryStaffList/计数三键；
 * 登录且会员命中 → memberInfo（53 键）+ salesPersonList（32 键行数组，前 100）+ deliveryStaffList（{total_count,list 4 键行}）
 * + userDiscountCount/deposit（分，Int 截断）/coupon（Int）；登录但会员查无 → 仅计数三键。
 * 恒在键：point_open_status（布尔）/point（Long；开启+登录才真实值否则 0）/frozen_point（**仅 CRM 覆写时**）/
 * cardInfo（9 键或 {}）/vipgrade（userVipGradeGet 结果或 {is_vip:false}）/is_open_popularize/is_promoter（popularize port）/
 * is_staff（恒在布尔）/staff_discount（**仅 is_staff=true**，(100-d)/10 折数）/weburl（{classhour,arranged}，配置存在时）/is_recharge_status（布尔）。
 * 副作用：数云 enhance 第三方查询（失败不影响）；其余只读。
 */
@Schema(name = "MembersFrontMemberInfoSuccessEnvelope")
public class MembersFrontMemberInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "会员详情聚合（键集随分支，见类注释）")
	public MembersFrontMemberInfoOuterDoc data;

	@Schema(name = "MembersFrontMemberInfoOuter", description = "会员详情外层（登录命中全键；匿名/查无为子集）")
	public static class MembersFrontMemberInfoOuterDoc {

		@Schema(description = "会员信息 53 键（**仅登录且会员命中**；脱敏后）")
		public MembersFrontMemberInfoDataDoc memberInfo;

		@ArraySchema(arraySchema = @Schema(description = "绑定导购行数组（32 键；仅登录命中；前 100）"),
				schema = @Schema(implementation = MembersFrontMemberSalespersonRowDoc.class))
		public List<MembersFrontMemberSalespersonRowDoc> salesPersonList;

		@Schema(description = "自提配送员（仅登录命中；{total_count,list}）")
		public DeliveryWrapperDoc deliveryStaffList;

		@Schema(description = "可用券数（status=1 计数，Int；仅登录）", example = "3")
		public Integer userDiscountCount;

		@Schema(description = "预存款（**分**，Int 截断 0..Int.MAX；仅登录）", example = "0")
		public Integer deposit;

		@Schema(description = "优惠券数（cash/discount 计数，Int；仅登录）", example = "2")
		public Integer coupon;

		@Schema(description = "积分功能开关（恒在；布尔）", example = "true")
		public Boolean point_open_status;

		@Schema(description = "积分（恒在；开启+登录=真实值（CRM 覆写可能），否则 0）", example = "100")
		public Long point;

		@Schema(description = "冻结积分（**仅 CRM 覆写行存在时**）", example = "0")
		public Long frozen_point;

		@Schema(description = "会员卡设置（恒在；9 键或 {}）")
		public MembersFrontMemberCardInfoDoc cardInfo;

		@Schema(description = "付费会员状态（恒在；userVipGradeGet(company,user,false) 四分支：无配置 3 键 {is_open,is_vip,is_had_vip}/配置行 9 键/持有行 14 键（vip_grade_id/vip_type/end_date/end_time yyyy-MM-dd/day/valid/lv_type/is_had_vip/is_vip/is_open/discount/grade_name/guide_title/background_pic_url）/空 {is_vip:false}；键随分支出现，不在此臆造并集 schema）")
		public MembersFrontUserVipDataDoc vipgrade;

		@Schema(description = "分销功能开关（恒在；布尔）", example = "false")
		public Boolean is_open_popularize;

		@Schema(description = "是否分销员（恒在；布尔）", example = "false")
		public Boolean is_promoter;

		@Schema(description = "是否专属人群员工（恒在；布尔）", example = "false")
		public Boolean is_staff;

		@Schema(description = "员工折扣（**仅 is_staff=true**；(100-d)/10 折数）", example = "8.5")
		public Object staff_discount;

		@Schema(description = "课时设置（配置存在时；{classhour,arranged} 字符串值）")
		public WebUrlDoc weburl;

		@Schema(description = "充值开关（恒在；布尔，Redis recharge_status）", example = "true")
		public Boolean is_recharge_status;
	}

	@Schema(name = "MembersFrontMemberDeliveryWrapper")
	public static class DeliveryWrapperDoc {

		@Schema(description = "配送员数（=list.size）", example = "0")
		public Integer total_count;

		@ArraySchema(arraySchema = @Schema(description = "配送员行（4 键）"),
				schema = @Schema(implementation = MembersFrontMemberDeliveryRowDoc.class))
		public List<MembersFrontMemberDeliveryRowDoc> list;
	}

	@Schema(name = "MembersFrontMemberWebUrl")
	public static class WebUrlDoc {

		@Schema(description = "课时链接（字符串化）", example = "")
		public String classhour;

		@Schema(description = "预约链接（字符串化）", example = "")
		public String arranged;
	}
}