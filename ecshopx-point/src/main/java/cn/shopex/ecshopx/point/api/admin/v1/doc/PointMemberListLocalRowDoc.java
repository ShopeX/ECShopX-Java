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


package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户积分列表本地分支行（**恒 20 键**，PointMemberListService.mapLocalLogRow:337-369
 * + enrichListWithMemberSummaries:386-414 追加 username/name/mobile）。
 * outin_type：income=0 且 outcome>0 → out，否则 in；point=income==0?outcome:income；
 * s_point=point_desc 最后全角冒号段 parseInt（失败 0）。类型证据 PointMemberLog 域。
 */
@Schema(name = "PointMemberListLocalRow")
public class PointMemberListLocalRowDoc {

	@Schema(description = "流水 ID", example = "1")
	public Long id;

	@Schema(description = "会员用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "流水类型码（本地 int）", example = "1")
	public Integer journal_type;

	@Schema(description = "积分描述（null → 空串）", example = "下单获得积分，当前剩余积分：100")
	public String point_desc;

	@Schema(description = "入账积分（null → 0）", example = "100")
	public Integer income;

	@Schema(description = "出账积分（null → 0）", example = "0")
	public Integer outcome;

	@Schema(description = "关联订单号（null → 空串）", example = "202311010001")
	public String order_id;

	@Schema(description = "收支方向（income=0 且 outcome>0 → out；否则 in）", example = "in")
	public String outin_type;

	@Schema(description = "本笔积分（income=0 取 outcome，否则 income）", example = "100")
	public Integer point;

	@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1700000000")
	public Integer updated;

	@Schema(description = "操作员（null → 空串）", example = "")
	public String operater;

	@Schema(description = "操作员备注（null → 空串）", example = "")
	public String operater_remark;

	@Schema(description = "外部 ID（null → 空串）", example = "")
	public String external_id;

	@Schema(description = "流水类型文案（PointMemberJournalTypeDescriptions 映射，未知 → 空串）", example = "下单获得积分")
	public String journal_type_desc;

	@Schema(description = "剩余积分（point_desc 最后「：」段 parseInt，失败 → 0）", example = "100")
	public Integer s_point;

	@Schema(description = "会员用户名（摘要查无 → 空串）", example = "user1")
	public String username;

	@Schema(description = "会员姓名（摘要查无 → 空串）", example = "张三")
	public String name;

	@Schema(description = "会员手机号（摘要查无 → 空串）", example = "13800138000")
	public String mobile;

}
