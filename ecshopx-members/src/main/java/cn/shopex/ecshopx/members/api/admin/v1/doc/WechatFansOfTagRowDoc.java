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
 * 仅 OpenAPI 文档；标签下用户列表行（恒 18 键）。
 * 证据：{@code WechatFansListService.toFanRowForTagFansEndpoint}（:193-214）逐键写入；类型来自 {@code WechatFans} 域。
 * **与微信用户列表行（WechatFansListRow）不同**：tagids 为原始 CSV 字符串（null→""），无 tags 富化数组；
 * tagpop/remarkpop 为库内原值（nullable，不做 null→false 归一）。
 */
@Schema(name = "WechatFansOfTagRow")
public class WechatFansOfTagRowDoc {

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "公众号 appid", example = "")
	public String authorizer_appid;

	@Schema(description = "是否订阅（boolean；本端点强制 true；nullable）", example = "true")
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

	@Schema(description = "标签 ID 原始 CSV 串（null → \"\"；无富化）", example = "100,101")
	public String tagids;

	@Schema(description = "列表标签弹出框标记（库内原值；nullable）", example = "false")
	public Boolean tagpop;

	@Schema(description = "列表备注弹出框标记（库内原值；nullable）", example = "false")
	public Boolean remarkpop;
}