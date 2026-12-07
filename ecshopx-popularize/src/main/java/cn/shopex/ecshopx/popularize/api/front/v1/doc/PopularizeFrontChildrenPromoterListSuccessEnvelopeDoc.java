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
 * 仅 OpenAPI 文档；下级推广员成功信封（标准 ApiResult，popularize front PromoterController.getChildrenpromoterList →
 * PromoterFrontChildrenPromoterListService.getChildrenpromoterList + 控制器脱敏）。
 * 证据：data 恒 2 键 {total_count,list}：promoter 按 pid=本人推广员 ID/is_promoter=1/disabled=0，created DESC 内存分页；
 * 行 22 基础键 + **identity_name 条件键**（共 23 声明键）（数云 OEM 且 identity_id>0 且名称命中）。
 * **控制器脱敏**：username/nickname → maskTruename（(n-1)*+末字符）；region_mobile/pmobile/mobile → maskMobile。
 * 本人非推广员/手机号查无会员 → {total_count:0,list:[]}。
 * **buy_type=buy/not_buy → data=null 省略**（ApiResult NON_NULL，仅 {code,msg}；服务照常执行——代码现状）。
 * 副作用：无（只读 SELECT）。
 */
@Schema(name = "PopularizeFrontChildrenPromoterListSuccessEnvelope")
public class PopularizeFrontChildrenPromoterListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "下级推广员分页（恒 2 键）")
	public PopularizeFrontChildrenPromoterListDataDoc data;

	@Schema(name = "PopularizeFrontChildrenPromoterListData")
	public static class PopularizeFrontChildrenPromoterListDataDoc {

		@Schema(description = "过滤后全量计数", example = "5")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = PopularizeFrontChildrenPromoterRowDoc.class),
				arraySchema = @Schema(description = "下级推广员行（22 基础键 + 条件 identity_name；created DESC）"))
		public List<PopularizeFrontChildrenPromoterRowDoc> list;
	}

	/** 行 23 声明键（22 基础 + identity_name 条件）。证据：getChildrenpromoterList 行组装 + 控制器脱敏。 */
	@Schema(name = "PopularizeFrontChildrenPromoterRow")
	public static class PopularizeFrontChildrenPromoterRowDoc {

		@Schema(description = "关系深度（直下级恒 1）", example = "1")
		public Integer relationship_depth;

		@Schema(description = "推广员主键", example = "2")
		public Long promoter_id;

		@Schema(description = "推广员主键（同 promoter_id）", example = "2")
		public Long id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "用户 ID（可 null）", example = "102")
		public Long user_id;

		@Schema(description = "上级推广员主键（本人）", example = "1")
		public Long pid;

		@Schema(description = "等级（域原样）", example = "1")
		public Integer grade_level;

		@Schema(description = "店铺状态（域原样）", example = "1")
		public Integer shop_status;

		@Schema(description = "是否推广员（过滤恒 1）", example = "1")
		public Integer is_promoter;

		@Schema(description = "是否禁用（过滤恒 0）", example = "0")
		public Integer disabled;

		@Schema(description = "是否购买（域原样）", example = "1")
		public Integer is_buy;

		@Schema(description = "绑定时间（Unix 秒；可 null）", example = "1765123200")
		public Integer created;

		@Schema(description = "上级手机号（**脱敏 maskMobile**；null → 空串）", example = "138****0000")
		public String pmobile;

		@Schema(description = "直下级数量", example = "0")
		public Long children_count;

		@Schema(description = "绑定日期（yyyy-MM-dd，Asia/Shanghai；created null → 空串）", example = "2026-12-07")
		public String bind_date;

		@Schema(description = "手机号（会员摘要；**脱敏 maskMobile**；无 → 空串）", example = "139****0000")
		public String mobile;

		@Schema(description = "用户名（会员摘要；**脱敏 (n-1)*+末字符**；无 → 空串）", example = "*四")
		public String username;

		@Schema(description = "区域手机号（**脱敏 maskMobile**；无 → 空串）", example = "")
		public String region_mobile;

		@Schema(description = "微信昵称（**脱敏 (n-1)*+末字符**；无 → 空串）", example = "**昵称")
		public String nickname;

		@Schema(description = "微信头像（无 → 空串）", example = "https://cdn.example.com/h.jpg")
		public String headimgurl;

		@Schema(description = "等级名称（等级配置显示名）", example = "初级推广员")
		public String promoter_grade_name;

		@Schema(description = "等级功能开关（**字符串** \"true\"/\"false\"）", example = "true")
		public String is_open_promoter_grade;

		@Schema(description = "身份名称（**条件键**：数云 OEM 且 identity_id>0 且名称命中）", example = "团长")
		public String identity_name;
	}
}