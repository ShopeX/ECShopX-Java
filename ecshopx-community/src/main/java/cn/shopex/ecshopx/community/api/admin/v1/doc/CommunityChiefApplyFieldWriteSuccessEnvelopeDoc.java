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

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；创建/修改配置字段成功信封，对应
 * {@code ConfigRequestFieldsApplicationService.handleData(entityToRowMap(...))}：
 * 16 实体键 + 8 派生键 = 24 键（validate_condition 解析回数组；range/radio_list 按类型派生）。
 */
@Schema(name = "CommunityChiefApplyFieldWriteSuccessEnvelope")
public class CommunityChiefApplyFieldWriteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配置字段对象（24 键）")
	public CommunityChiefApplyFieldRowDoc data;

	@Schema(name = "CommunityChiefApplyFieldRow", description = "配置字段行（16 实体键 + 8 派生键）")
	public static class CommunityChiefApplyFieldRowDoc {

		@Schema(description = "字段行 id", example = "101")
		public Integer id;

		@Schema(description = "公司 id", example = "1")
		public Integer company_id;

		@Schema(description = "店铺 id（0 平台）", example = "0")
		public Integer distributor_id;

		@Schema(description = "模块类型（本接口固定 2 社区团购团长信息）", example = "2")
		public Integer module_type;

		@Schema(description = "字段名称（预置 key 时以配置名回显）", example = "紧急联系人")
		public String label;

		@Schema(description = "字段 key（非预置创建后为 md5(\"config_request_field_{id}\")）", example = "9e107d9d372bb6826bd81d3542a419d6")
		public String key_name;

		@Schema(description = "是否预置字段：1 是 / 0 否", example = "0")
		public Integer is_preset;

		@Schema(description = "是否开启：1 是 / 0 否（必须开启且必填 key 强制 1）", example = "1")
		public Integer is_open;

		@Schema(description = "是否必填：1 是 / 0 否（必须开启且必填 key 强制 1）", example = "1")
		public Integer is_required;

		@Schema(description = "是否可编辑：1 是 / 0 否", example = "1")
		public Integer is_edit;

		@Schema(description = "字段类型：1 文本 / 2 数字 / 3 日期 / 4 单选项 / 5 多选项 / 6 手机号 / 7 图片", example = "1")
		public Integer field_type;

		@Schema(
				description =
						"校验条件（JSON 解析回数组：数字/日期为 [{value:\"start,end\",label:\"取值范围\",is_checked:0}]；"
								+ "单选/多选为选项数组（value=下标, label, is_checked, 可含 key）；其他类型 []）",
				example = "[]")
		public List<Object> validate_condition;

		@Schema(description = "必填提示文案", example = "请填写紧急联系人")
		public String alert_required_message;

		@Schema(description = "校验失败提示文案（缺省空串）", example = "格式不正确")
		public String alert_validate_message;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		// ── 派生键 ──

		@Schema(description = "字段类型中文名（文本/数字/日期/单选项/多选项/手机号/图片；未知空串）", example = "文本")
		public String field_type_desc;

		@Schema(description = "创建时间描述（系统时区 yyyy-MM-dd HH:mm:ss）", example = "2023-11-15 06:13:20")
		public String created_desc;

		@Schema(description = "更新时间描述（同上）", example = "2023-11-15 06:13:20")
		public String updated_desc;

		@Schema(description = "是否「必须开启且必填」预置 key：1 是 / 0 否", example = "0")
		public Integer is_must_start_required;

		@Schema(description = "是否配置默认字段 key：1 是 / 0 否", example = "0")
		public Integer is_default;

		@Schema(description = "模块类型中文名（固定「社区团购团长信息」）", example = "社区团购团长信息")
		public String module_type_desc;

		@Schema(
				description =
						"取值范围回显（数字/日期：{start,end}——由 validate_condition value 逗号拆分，非数字段为 null；"
								+ "其他类型恒 []）",
				example = "[]")
		public Object range;

		@Schema(
				description =
						"选项回显（单选/多选：[{key,value(字符串),label,is_checked}]；其他类型恒 []）",
				example = "[]")
		public Object radio_list;
	}
}