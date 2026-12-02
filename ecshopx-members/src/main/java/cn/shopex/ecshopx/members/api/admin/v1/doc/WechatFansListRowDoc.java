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
import java.util.List;

/**
 * 仅 OpenAPI 文档；微信用户列表行（恒 19 键）。
 * 证据：{@code WechatFansListService.toFanRow}（:237-259，18 键含内部 tagids_csv）+
 * {@code enrichTagNamesForRow}（:268-292）——tagids_csv 拆分为 tags（{tag_id,tag_name,total} 数组，仅匹配本公司本 appid 标签）+
 * tagids（匹配 ID 字符串数组），**移除 tagids_csv** → 最终 19 键。类型来自 {@code WechatFans} 域。
 */
@Schema(name = "WechatFansListRow")
public class WechatFansListRowDoc {

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "公众号 appid", example = "")
	public String authorizer_appid;

	@Schema(description = "是否订阅（boolean；nullable）", example = "true")
	public Boolean subscribed;

	@Schema(description = "微信 open_id", example = "")
	public String open_id;

	@Schema(description = "昵称", example = "微信用户")
	public String nickname;

	@Schema(description = "性别（0 未知 / 1 男 / 2 女；nullable）", example = "1")
	public Integer sex;

	@Schema(description = "市（nullable）", example = "")
	public String city;

	@Schema(description = "国（nullable）", example = "")
	public String country;

	@Schema(description = "省（nullable）", example = "")
	public String province;

	@Schema(description = "语言（nullable）", example = "zh_CN")
	public String language;

	@Schema(description = "头像 URL（nullable）", example = "")
	public String headimgurl;

	@Schema(description = "订阅时间（Unix 秒；nullable）", example = "1700000000")
	public Integer subscribe_time;

	@Schema(description = "unionid（nullable）", example = "")
	public String unionid;

	@Schema(description = "备注（nullable）", example = "")
	public String remark;

	@Schema(description = "分组 ID（nullable）", example = "0")
	public Integer groupid;

	@Schema(description = "列表标签弹出框标记（nullable）", example = "false")
	public Boolean tagpop;

	@Schema(description = "列表备注弹出框标记（nullable）", example = "false")
	public Boolean remarkpop;

	@Schema(description = "标签详情数组（tagids_csv 匹配本公司本 appid 标签；无 → []）")
	public List<WechatFansListTagItemDoc> tags;

	@Schema(description = "匹配标签 ID 字符串数组（与 tags 对应；无 → []）")
	public List<String> tagids;

	/** tags 元素（selectTagsWithBindCount：tag_id/tag_name/total 绑定数）。 */
	@Schema(name = "WechatFansListTagItem")
	public static class WechatFansListTagItemDoc {

		@Schema(description = "微信标签 ID", example = "1")
		public Long tag_id;

		@Schema(description = "标签名", example = "高价值")
		public String tag_name;

		@Schema(description = "标签绑定粉丝数（COUNT）", example = "10")
		public Long total;
	}
}