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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；标签列表成功信封（**标准 ApiResult**，wsugc front
 * TagController.getTagList → FrontUgcTagListService.buildH5TagList）。
 *
 * <p>**data 双形态**：**命中总数为 0 → 空数组 []**；否则对象 {list, total_count}（键按字母序）。
 *
 * <p>行 = TagDetailService.toH5ListRowMap：**16 基础键 + 派生键**（键按字母序）。
 * 与标签详情的关键差异：formatDetail 的 stripMobileWhenNoUser 为 **false**，
 * 因此 **mobile 键恒在**（值可为 null），user_id 为 0/null 时也不移除。
 *
 * <p>派生：created>0 追加 **created_text 与 updated_text（同值）**；
 * **manual_verify_time>0 被替换为 yyyy-MM-dd HH:mm:ss 文本**；status_text（列表只取 status=1 → 恒「审核通过」）；
 * user_id≠0 追加 userInfo（H5 白名单 username/avatar/headimgurl/nickname/user_id 中存在的键，**不含 mobile**）；
 * **ai_verify_time：null 保持 null、0 → 字符串 "0"、其它保持数值**。
 *
 * <p>**tag_name 非空时**每行追加 **rank**（tag_name 与入参完全相等 → -1，否则为 tag_id），
 * 并按 rank 升序、tag_id 升序**覆盖 SQL 排序**；无 tag_name 时无 rank 键。
 *
 * <p>副作用：无（只读 SELECT + 会员资料）。
 */
@Schema(
		name = "WsugcFrontTagListSuccessEnvelope",
		description = "标签列表成功信封（标准 ApiResult；data 为 {list,total_count} 或空数组 []）")
public class WsugcFrontTagListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "分页标签（total_count>0 → {list,total_count}；**total_count=0 → 空数组 []**）",
			oneOf = {WsugcFrontTagListDataDoc.class, List.class})
	public Object data;

	@Schema(name = "WsugcFrontTagListData", description = "分页标签（list/total_count；键按字母序）")
	public static class WsugcFrontTagListDataDoc {

		@Schema(description = "标签行（无 tag_name：p_order 升序 + created 降序；有 tag_name：rank 升序 + tag_id 升序）")
		@ArraySchema(
				arraySchema = @Schema(description = "标签行"),
				schema = @Schema(implementation = WsugcFrontTagListRowDoc.class))
		public List<WsugcFrontTagListRowDoc> list;

		@Schema(description = "命中总数（selectCount，非本页条数）", example = "12")
		public Long total_count;
	}

	@Schema(name = "WsugcFrontTagListRow", description = "标签列表行（16 基础键 + 派生/条件键；键按字母序）")
	public static class WsugcFrontTagListRowDoc {

		@Schema(description = "标签 ID", example = "5")
		public Long tag_id;

		@Schema(description = "标签名称", example = "穿搭")
		public String tag_name;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "排序值", example = "0")
		public Integer p_order;

		@Schema(description = "创建人会员 ID（**输出 int**；null → 0）", example = "102")
		public Integer user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "是否启用（**查询限定 enabled=1 → 恒 1**）", example = "1")
		public Integer enabled;

		@Schema(description = "审核状态（**查询限定 status=1 → 恒 1**）", example = "1")
		public Integer status;

		@Schema(description = "经手管理员 ID（可 null）", example = "0", nullable = true)
		public Long operator_id;

		@Schema(description = "来源（1 用户 / 2 官方；可 null）", example = "1", nullable = true)
		public Integer source;

		@Schema(description = "更新时间（Unix 秒；可 null）", example = "1765123200", nullable = true)
		public Integer updated;

		@Schema(
				description = "机器审核时间（**null 保持 null；0 → 字符串 \"0\"；其它为数值**）",
				example = "0",
				nullable = true)
		public Object ai_verify_time;

		@Schema(
				description = "人工审核时间（**>0 时为 yyyy-MM-dd HH:mm:ss 文本**；否则数值 0）",
				example = "0")
		public Object manual_verify_time;

		@Schema(description = "人工拒绝原因（可 null）", example = "", nullable = true)
		public String manual_refuse_reason;

		@Schema(description = "机器拒绝原因（可 null）", example = "", nullable = true)
		public String ai_refuse_reason;

		@Schema(
				description = "手机号（**列表恒返回该键**，与详情不同：user_id 为 0/null 也不移除；值可 null）",
				example = "13800000000",
				nullable = true)
		public String mobile;

		@Schema(description = "**条件键**：创建时间文本 yyyy-MM-dd HH:mm:ss（created>0 才有）", example = "2026-12-07 20:00:00")
		public String created_text;

		@Schema(description = "**条件键**：更新时间文本（**与 created_text 同值**）", example = "2026-12-07 20:00:00")
		public String updated_text;

		@Schema(description = "状态文案（列表只取 status=1 → **恒「审核通过」**）", example = "审核通过")
		public String status_text;

		@Schema(
				description = "**条件键（user_id≠0）**：创建人资料（H5 白名单 username/avatar/headimgurl/nickname/user_id 中存在的键；**不含 mobile**）",
				example = "{\"nickname\":\"张三\",\"user_id\":102}")
		public Map<String, Object> userInfo;

		@Schema(
				description = "**条件键（仅传 tag_name 时存在）**：内存排序权重（tag_name 与入参完全相等 → -1；否则为 tag_id）",
				example = "-1")
		public Long rank;
	}
}