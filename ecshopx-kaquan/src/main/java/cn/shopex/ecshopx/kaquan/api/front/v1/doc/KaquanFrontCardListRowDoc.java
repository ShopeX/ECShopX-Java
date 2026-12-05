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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 卡券列表行（allOf 基础 72 键 + 列表追加键）。
 * 证据：{@code DiscountCardKaquanListByItemIdQueryService.query} 追加 get_num/use_num（发放/核销计数）、
 * date_status（0 未知/1 未开始/2 进行中/3 已结束）；{@code DiscountCardWxappGetCardListService.build} 追加
 * button_status（恒 {label:get,text:领取}；登录且 get_limit>0≤user_get_num → {label:get_invalid,text:已领取}）、
 * distributor_list/distributor_info（{@code DistributorCouponListAppendService}：distributor_id=0 → 平台自营占位
 * 73 键；>0 命中 → 4 键简要；>0 未命中 → list=[] / info={}）；
 * 登录态条件键 user_get_num/ifget/gameOver/numNull（仅 claims.user_id>0；ifget/gameOver/numNull 仅触发时=1）；
 * work_userid 条件键 salesperson_get_num（导购已发放计数）。
 */
@Schema(
		name = "KaquanFrontCardListRow",
		description = "H5 卡券列表行（基础 72 键 + 追加键；条件键见各字段说明）",
		allOf = {KaquanFrontCardListRowBaseDoc.class})
public class KaquanFrontCardListRowDoc {

	@Schema(description = "已发放总数（kaquan_user_discount 计数；无则 0）", example = "3")
	public Integer get_num;

	@Schema(description = "已核销总数（计数；无则 0）", example = "1")
	public Integer use_num;

	@Schema(description = "日期状态：0 未知 / 1 未开始 / 2 进行中 / 3 已结束（按改写后的 begin_date/end_date 判定）", example = "2")
	public Integer date_status;

	@Schema(description = "领取按钮（恒在；label=get text=领取；登录且达领取上限 → label=get_invalid text=已领取）")
	public ButtonStatusDoc button_status;

	@ArraySchema(arraySchema = @Schema(description = "店铺简要列表（distributor_id=0 → [平台自营占位 73 键]；>0 命中 → [4 键简要]；未命中 → []）"))
	public List<Object> distributor_list;

	@Schema(description = "店铺信息双形态：distributor_id=0 → 平台自营占位 73 键（KaquanFrontDistributorSelfInfo）；>0 命中 → 4 键简要；未命中 → {}",
			oneOf = {KaquanFrontDistributorSelfInfoDoc.class, KaquanFrontDistributorBriefDoc.class})
	public Object distributor_info;

	@Schema(description = "当前用户已领取数（**仅登录态** claims.user_id>0；无则 0）", example = "0")
	public Integer user_get_num;

	@Schema(description = "已达领取上限标记（仅登录且 get_limit>0 且 get_limit≤user_get_num 时=1；否则无本键）", example = "1")
	public Integer ifget;

	@Schema(description = "已过期标记（仅登录且 end_date>0 且 ≤now 时=1；否则无本键）", example = "1")
	public Integer gameOver;

	@Schema(description = "已领完标记（仅登录且 quantity≤get_num 时=1；否则无本键）", example = "1")
	public Integer numNull;

	@Schema(description = "导购已发放计数（**仅传 work_userid/userWorkId**；按 salesperson work_userid 统计；无则 0）", example = "0")
	public Integer salesperson_get_num;

	@Schema(name = "KaquanFrontCardButtonStatus", description = "领取按钮状态")
	public static class ButtonStatusDoc {

		@Schema(description = "按钮标签：get 可领取 / get_invalid 已领取", example = "get")
		public String label;

		@Schema(description = "按钮文案：领取 / 已领取", example = "领取")
		public String text;
	}
}