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
 * 仅 OpenAPI 文档；微信标签列表单行（{@code WechatTagsMapper.selectTagsWithBindCount} @Select 固定 3 列别名：
 * tag_id（wechat_tags.tag_id，bigint）/ tag_name（wechat_tags.tag_name，varchar）/ total（COUNT(b.open_id)，
 * LEFT JOIN wechatfans_bind_wechattag 按 tag_id+company_id+authorizer_appid 匹配的绑定粉丝数，无绑定为 0）。
 */
@Schema(name = "WechatFansTagsListRow")
public class WechatFansTagsListRowDoc {

	@Schema(description = "微信标签 ID（wechat_tags.tag_id，bigint）", example = "100")
	public Long tag_id;

	@Schema(description = "标签名称（wechat_tags.tag_name）", example = "高价值")
	public String tag_name;

	@Schema(description = "绑定该标签的粉丝数（COUNT(b.open_id)，LEFT JOIN，无绑定为 0）", example = "3")
	public Long total;
}