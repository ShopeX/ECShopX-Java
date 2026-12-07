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

package cn.shopex.ecshopx.point.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 会员积分记录列表成功信封（标准 ApiResult，point front PointMemberController.lists）。
 * 证据：PointMemberListService.lists（front 重载）—— data 恒 2 键 {total_count,list}，**行双分支**：
 * 1) 对接开关关 → 本地 point_member_log（company+user，created DESC；outin_type=outcome → outcome>0，
 *    其余非空 → income>0）→ 行 **17 键**（mapLocalLogRow：outin_type in/out 归一、point=income||outcome、
 *    journal_type_desc 文案映射、s_point 从 point_desc「：」段解析）；
 * 2) 开关开 → Hope/DmCrm 第三方分页（DmCrmPointDetailListHttpService.mapHopeItemToRow）→
 *    行 16 键（无 id/outin_type/journal_type_desc；多 order_remark/remark；effect_time 移除转 **effectTime**，
 *    未生效行〔now<effectTime〕剔除；created 覆写 effectTime；updated 覆写空串）——见 HopeRow。
 * 副作用：无（只读 SELECT；Hope 分支第三方 HTTP 查询）。
 */
@Schema(name = "PointFrontMemberListSuccessEnvelope")
public class PointFrontMemberListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "积分明细分页（恒 2 键）")
	public PointFrontMemberListDataDoc data;

	@Schema(name = "PointFrontMemberListData")
	public static class PointFrontMemberListDataDoc {

		@Schema(description = "全量计数（本地过滤后计数；Hope 分支第三方 totalCount〔outin_type 页内过滤不回改〕）", example = "20")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(oneOf = {
					PointFrontMemberLocalRowDoc.class,
					PointFrontMemberHopeRowDoc.class
				}),
				arraySchema = @Schema(description = "积分明细行（本地 17 键 / Hope 17 键差集，双形态 oneOf）"))
		public List<Object> list;
	}

	/** 本地行 17 键。证据：mapLocalLogRow:337-369。 */
	@Schema(name = "PointFrontMemberLocalRow", description = "本地积分明细行（对接开关关，恒 17 键）")
	public static class PointFrontMemberLocalRowDoc {

		@Schema(description = "日志自增 ID", example = "1")
		public Long id;

		@Schema(description = "用户 ID", example = "101")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "账务类型（域原样）", example = "order")
		public String journal_type;

		@Schema(description = "积分说明（null → 空串）", example = "购物赠送")
		public String point_desc;

		@Schema(description = "收入积分（null → 0）", example = "100")
		public Integer income;

		@Schema(description = "支出积分（null → 0）", example = "0")
		public Integer outcome;

		@Schema(description = "关联订单号（null → 空串）", example = "202612070001")
		public String order_id;

		@Schema(description = "收支方向（income>0 或双 0 → in；仅 outcome>0 → out）", allowableValues = {"in", "out"}, example = "in")
		public String outin_type;

		@Schema(description = "本次积分（income==0 ? outcome : income）", example = "100")
		public Integer point;

		@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1765123200")
		public Integer updated;

		@Schema(description = "操作人（null → 空串）", example = "")
		public String operater;

		@Schema(description = "操作备注（null → 空串）", example = "")
		public String operater_remark;

		@Schema(description = "外部单号（null → 空串）", example = "")
		public String external_id;

		@Schema(description = "账务类型文案（journal_type 映射）", example = "购物赠送")
		public String journal_type_desc;

		@Schema(description = "特殊积分（point_desc「：」分段解析；无 → 0）", example = "0")
		public Integer s_point;
	}

	/** Hope 行（front 变换后 17 键）。证据：mapHopeItemToRow + listsBranchHopeFront 变换。 */
	@Schema(name = "PointFrontMemberHopeRow", description = "Hope/DmCrm 积分明细行（对接开关开；无 id/outin_type/journal_type_desc）")
	public static class PointFrontMemberHopeRowDoc {

		@Schema(description = "用户 ID（请求 userId）", example = "101")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "账务类型（memberIntegralCode 标签映射；未知 → 空串）", example = "购物赠送")
		public String journal_type;

		@Schema(description = "积分说明（memberIntegralName）", example = "购物赠送")
		public String point_desc;

		@Schema(description = "收入积分（interval 正 → 绝对值）", example = "100")
		public Integer income;

		@Schema(description = "支出积分（interval 负 → 绝对值）", example = "0")
		public Integer outcome;

		@Schema(description = "关联订单号（orelationId '-' 前段）", example = "202612070001")
		public String order_id;

		@Schema(description = "创建时间（createTime 毫秒/1000；**effectTime 生效时覆写为 effectTime**）", example = "1765123200")
		public Long created;

		@Schema(description = "更新时间（**front 恒覆写空串**）", example = "")
		public String updated;

		@Schema(description = "外部单号（恒空串）", example = "")
		public String external_id;

		@Schema(description = "操作人（恒空串）", example = "")
		public String operater;

		@Schema(description = "操作备注（恒空串）", example = "")
		public String operater_remark;

		@Schema(description = "特殊积分", example = "0")
		public Integer s_point;

		@Schema(description = "本次积分（interval 绝对值）", example = "100")
		public Integer point;

		@Schema(description = "生效时间（**effect_time 移除后键名 effectTime**；毫秒/1000；未生效行已剔除）", example = "1765123200")
		public Long effectTime;

		@Schema(description = "订单备注（orelationId--relationId 拼接）", example = "202612070001--R1")
		public String order_remark;

		@Schema(description = "备注（第三方 remark）", example = "")
		public String remark;
	}
}