/**
 * Copyright 2019-2026 ShopeeX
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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新会员基础信息响应行（data，恒 20 键，members_info 回读）。
 * 证据：{@code AdminMemberMembersInfoUpdateService.updateMember}（:155）返回
 * {@code MemberAccountService.toMembersInfoApiMap(fresh, false)}（:1274-1304）；类型来自 {@code MembersInfo} 域。
 * **other_params 为规范 JSON 字符串**（structured=false；空/{} → "[]"）；habbit 为 JSON 数组（本端点写入 {name,ischecked} 行）；
 * sex null→0；created/updated null→0；isGetWxInfo 由 other_params.isGetWxInfo（true/"true"）推导。
 */
@Schema(name = "MembersMemberBasicUpdateRow")
public class MembersMemberBasicUpdateRowDoc {

	@Schema(description = "会员 user_id", example = "1001")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "用户名（nullable）", example = "张三")
	public String username;

	@Schema(description = "姓名（nullable）", example = "张三")
	public String name;

	@Schema(description = "头像（nullable）", example = "")
	public String avatar;

	@Schema(description = "性别（null → 0）", example = "1")
	public Integer sex;

	@Schema(description = "生日（yyyy-MM-dd；nullable）", example = "1990-01-01")
	public String birthday;

	@Schema(description = "地址（nullable）", example = "上海市")
	public String address;

	@Schema(description = "邮箱（nullable）", example = "a@example.com")
	public String email;

	@Schema(description = "行业（nullable）", example = "互联网")
	public String industry;

	@Schema(description = "收入（nullable）", example = "10000")
	public String income;

	@Schema(description = "学历（nullable）", example = "本科")
	public String edu_background;

	@Schema(description = "爱好行数组（JSON 数组解析；本端点写入 {name,ischecked} 行；空/非数组 → []）")
	public List<MembersMemberBasicUpdateHabbitRowDoc> habbit;

	@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒；null → 0）", example = "1700000000")
	public Long updated;

	@Schema(description = "是否有消费（boolean）", example = "false")
	public Boolean have_consume;

	@Schema(description = "其他参数（**规范 JSON 字符串**；空/{} → \"[]\"）", example = "[]")
	public String other_params;

	@Schema(description = "是否授权获取微信信息（由 other_params.isGetWxInfo true/\"true\" 推导）", example = "false")
	public Boolean isGetWxInfo;

	@Schema(description = "数云会员 ID（nullable）", example = "")
	public String dm_member_id;

	@Schema(description = "数云卡号（nullable）", example = "")
	public String dm_card_no;

	/** habbit 元素（本端点 buildHabbitRowsForPostdata 写入的固定 2 键行）。 */
	@Schema(name = "MembersMemberBasicUpdateHabbitRow")
	public static class MembersMemberBasicUpdateHabbitRowDoc {

		@Schema(description = "爱好名称（注册设置模板项）", example = "阅读")
		public String name;

		@Schema(description = "是否选中（**字符串** \"true\"/\"false\"）", example = "true")
		public String ischecked;
	}
}