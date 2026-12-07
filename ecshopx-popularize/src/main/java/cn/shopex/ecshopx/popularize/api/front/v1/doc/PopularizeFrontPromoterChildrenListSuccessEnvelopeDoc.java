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
 * 仅 OpenAPI 文档；下级列表成功信封（标准 ApiResult，popularize front PromoterController.getPromoterchildrenList →
 * PromoterFrontPromoterChildrenListService.getPromoterchildrenList，buy / not_buy 各查一次）。
 *
 * <p>证据：控制器先组装 {@code data={buy:段, not_buy:段}}，再按 isBuy / buy_type 决定外层：
 * <ul>
 *   <li>isBuy 真值（**参数缺省即真**）→ data = {buy, not_buy, all}；
 *       **all 是 buy 段浅拷贝后 putAll(not_buy 段) 的结果**，即 total_count/list **被 not_buy 段覆盖**（代码现状，非合并）</li>
 *   <li>isBuy 假值 + buy_type=buy → data **直接是 buy 段** {total_count,list}</li>
 *   <li>isBuy 假值 + buy_type=not_buy → data **直接是 not_buy 段**</li>
 *   <li>isBuy 假值 + 其他 buy_type → data = {buy, not_buy}</li>
 * </ul>
 *
 * <p>每段：以本人推广员 id 为根做 **2 层 BFS**（relationship_depth 1/2），条件 company_id + disabled=0 +
 * is_buy=1|0（数云 OEM 追加 is_promoter=0），created DESC 排序后**内存分页**；
 * 再剔除 disabled≠0 / user_id≤0 / 非活跃会员的行。本人无推广员行 → {total_count:0,list:[]}。
 *
 * <p>行 22 基础键 + 条件 identity_name（数云 OEM 且 identity_id&gt;0 且名称命中），共 23 声明键。
 * 控制器脱敏：username/nickname → maskTruename；mobile/pmobile/region_mobile → maskMobile。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PopularizeFrontPromoterChildrenListSuccessEnvelope",
		description = "下级列表成功信封（data 四形态：{buy,not_buy,all} / {buy,not_buy} / 单段）")
public class PopularizeFrontPromoterChildrenListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"结果四形态（互斥）：① isBuy 真值（含缺省）→ {buy,not_buy,all}；② isBuy 假值且 buy_type 非 buy/not_buy → {buy,not_buy}；"
							+ "③ isBuy 假值 + buy_type=buy → 直接 buy 段；④ isBuy 假值 + buy_type=not_buy → 直接 not_buy 段。"
							+ "完整样例见本操作 200 响应的 examples",
			oneOf = {
				PopularizeFrontPromoterChildrenAllDoc.class,
				PopularizeFrontPromoterChildrenPairDoc.class,
				PopularizeFrontPromoterChildrenSegmentDoc.class
			})
	public Object data;

	/** 形态①：{@code payload.put("all", all)}，all 的键被 not_buy 段覆盖。 */
	@Schema(name = "PopularizeFrontPromoterChildrenAll", description = "三段包裹（isBuy 真值时）")
	public static class PopularizeFrontPromoterChildrenAllDoc {

		@Schema(description = "已购下级段（is_buy=1）")
		public PopularizeFrontPromoterChildrenSegmentDoc buy;

		@Schema(description = "未购下级段（is_buy=0）")
		public PopularizeFrontPromoterChildrenSegmentDoc not_buy;

		@Schema(
				description =
						"**并非两段合并**：buy 段浅拷贝后 putAll(not_buy 段)，total_count/list 均被 not_buy 段覆盖，"
								+ "实际内容等同 not_buy 段（代码现状）")
		public PopularizeFrontPromoterChildrenSegmentDoc all;
	}

	/** 形态②：{@code data={buy,not_buy}}。 */
	@Schema(name = "PopularizeFrontPromoterChildrenPair", description = "双段包裹（isBuy 假值且 buy_type 非 buy/not_buy）")
	public static class PopularizeFrontPromoterChildrenPairDoc {

		@Schema(description = "已购下级段（is_buy=1）")
		public PopularizeFrontPromoterChildrenSegmentDoc buy;

		@Schema(description = "未购下级段（is_buy=0）")
		public PopularizeFrontPromoterChildrenSegmentDoc not_buy;
	}

	/** 单段：{@code result.put("total_count", ...)} + {@code result.put("list", ...)}。 */
	@Schema(name = "PopularizeFrontPromoterChildrenSegment", description = "下级分页段（恒 2 键）")
	public static class PopularizeFrontPromoterChildrenSegmentDoc {

		@Schema(description = "过滤后全量计数（内存分页前的 size）", example = "3")
		public Long total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "下级行（22 基础键 + 条件 identity_name；created DESC；无数据 → []）"),
				schema = @Schema(implementation = PopularizeFrontPromoterChildrenRowDoc.class))
		public List<PopularizeFrontPromoterChildrenRowDoc> list;
	}

	/**
	 * 行 23 声明键 = 14 BFS 基础键（{@code promoterEntityToRowMap}）+ 8 富化键（{@code formatPageRows}）
	 * + 条件 identity_name。脱敏由控制器 {@code applyChildrenPromoterListSensitiveMasking} 施加。
	 */
	@Schema(name = "PopularizeFrontPromoterChildrenRow", description = "下级行（22 基础键 + 条件 identity_name）")
	public static class PopularizeFrontPromoterChildrenRowDoc {

		@Schema(description = "会员用户名（**脱敏 maskTruename**：(n-1) 个 * + 末字符；无会员摘要 → 空串）", example = "*三")
		public String username;

		@Schema(description = "会员手机号（**脱敏 maskMobile**：前 3 位 + ****** + 第 10 位起；无 → 空串）", example = "139******0000")
		public String mobile;

		@Schema(description = "关系深度（BFS 层数，1 直下级 / 2 间下级）", example = "1")
		public Integer relationship_depth;

		@Schema(description = "推广员主键", example = "5")
		public Long id;

		@Schema(description = "推广员主键（同 id，**Long 非字符串**）", example = "5")
		public Long promoter_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "下级会员 ID（可 null）", example = "105")
		public Long user_id;

		@Schema(description = "上级推广员主键", example = "2")
		public Long pid;

		@Schema(description = "推广员等级（域原样）", example = "1")
		public Integer grade_level;

		@Schema(description = "开店状态 0 未开店 1 已开店 2 申请中 3 禁用 4 审核拒绝", example = "0")
		public Integer shop_status;

		@Schema(description = "是否为推广员（数云 OEM 过滤为 0；否则域原样）", example = "1")
		public Integer is_promoter;

		@Schema(description = "是否禁用（过滤恒 0）", example = "0")
		public Integer disabled;

		@Schema(description = "是否有购买记录（该段固定 1 或 0）", example = "1")
		public Integer is_buy;

		@Schema(description = "绑定时间（Unix 秒；可 null）", example = "1765123200")
		public Integer created;

		@Schema(description = "推广员身份 ID（默认 0）", example = "0")
		public Long identity_id;

		@Schema(description = "上级手机号（null → 空串；**脱敏 maskMobile**）", example = "138******0000")
		public String pmobile;

		@Schema(description = "该下级的直下级数量（countDirectChildrenByPidList；无 → 0）", example = "0")
		public Long children_count;

		@Schema(description = "绑定日期（yyyy-MM-dd，**Asia/Shanghai**；created 为 null → 空串）", example = "2026-12-07")
		public String bind_date;

		@Schema(description = "等级显示名（等级配置解析）", example = "初级推广员")
		public String promoter_grade_name;

		@Schema(description = "等级功能开关（**字符串** \"true\"/\"false\"）", example = "true")
		public String is_open_promoter_grade;

		@Schema(description = "微信昵称（**脱敏 maskTruename**；无资料 → 空串）", example = "**昵称")
		public String nickname;

		@Schema(description = "微信头像（**不脱敏**；无资料 → 空串）", example = "https://cdn.example.com/h.jpg")
		public String headimgurl;

		@Schema(description = "区域手机号（**脱敏 maskMobile**；无 → 空串）", example = "")
		public String region_mobile;

		@Schema(
				description = "身份名称（**条件键**：数云 OEM 且 identity_id>0 且身份名称命中时才出现）",
				example = "团长")
		public String identity_name;
	}
}