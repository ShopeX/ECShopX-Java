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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 更新会员免校验入参（front MembersController.updateMemberNotUseValidationConfig，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin；
 * **控制器仅透传 username/avatar 两键（containsKey 才传）**——服务层其余字段分支在本端点不可达。
 * **副作用注意**：memberInfoUpdate 对未传 other_params 的请求会把 other_params 重置为 "[]"。
 * claims.unionid+open_id 均非空时同步 wechat_users（headimgurl/nickname）。
 */
@Schema(name = "MembersFrontMemberinfoUpdateBody", description = "更新会员免校验入参（仅 username/avatar 两键生效；无必填）")
public class MembersFrontMemberinfoUpdateBodyDoc {

	@Schema(description = "用户名（可选；containsKey 才更新；同步 wechat_users.nickname）", example = "小明")
	public String username;

	@Schema(description = "头像 URL（可选；containsKey 才更新；同步 wechat_users.headimgurl）", example = "https://cdn.example.com/a.png")
	public String avatar;
}
