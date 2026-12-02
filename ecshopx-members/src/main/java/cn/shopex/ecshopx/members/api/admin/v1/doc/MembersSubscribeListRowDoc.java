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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；订阅列表行（13 基础键 + 2 条件键 = 15 schema 键）。
 * 证据：{@code MembersSubscribeNoticeListService.toSubscribeListRowMap}（:251-267，13 键）+
 * getLists（:139-171）——user_id≠0 时 username（members_info.username 优先，members.username 兜底，均无 → "匿名"；**库内原值，不解密**）；
 * sub_type=goods 时 item_name（rel_id=0 → ""；否则商品名多语言切片，查无 → ""）。
 * 类型来自 {@code SubscribeNotice} 域（表 members_subscribe_notice）。
 */
@Schema(name = "MembersSubscribeListRow")
public class MembersSubscribeListRowDoc {

	@Schema(description = "订阅 ID", example = "1")
	public Long sub_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "会员 user_id", example = "1001")
	public Long user_id;

	@Schema(description = "微信 open_id", example = "")
	public String open_id;

	@Schema(description = "关联 ID（goods 时为商品 ID；nullable）", example = "1")
	public Long rel_id;

	@Schema(description = "订阅类型（goods 商品缺货通知等；缺省 goods）", example = "goods")
	public String sub_type;

	@Schema(description = "订阅备注（nullable）", example = "")
	public String remarks;

	@Schema(description = "通知状态（NO 未通知 / SUCCESS 已通知 / ERROR 通知失败）", example = "NO")
	public String sub_status;

	@Schema(description = "通知失败原因（nullable）", example = "")
	public String err_reason;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "订阅来源（wechat 微信 / alipay 支付宝）", example = "wechat")
	public String source;

	@Schema(description = "店铺 ID（缺省 0）", example = "0")
	public Integer distributor_id;

	@Schema(description = "用户名（**仅 user_id≠0**：members_info 优先、members 兜底、均无 → \"匿名\"；库内原值不解密）", example = "张三")
	public String username;

	@Schema(description = "商品名（**仅 sub_type=goods**：多语言切片；rel_id=0/查无 → \"\"）", example = "示例商品")
	public String item_name;
}