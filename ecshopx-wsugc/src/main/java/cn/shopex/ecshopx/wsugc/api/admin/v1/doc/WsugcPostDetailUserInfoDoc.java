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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；笔记详情 userInfo（两形态）。
 * user_id 非 0：member+wechat 合并后白名单键（source=2 → username/avatar/headimgurl/nickname/user_id 5 键；否则 +mobile 6 键；存在者，键排序）。
 * **user_id=0（官方笔记）：恒 2 键 nickname/headimgurl（取 UGC 官方账号设置 official.nickname/official.headerimgurl，缺省空串）**。
 */
@Schema(name = "WsugcPostDetailUserInfo")
public class WsugcPostDetailUserInfoDoc {

	@Schema(description = "昵称（官方形态=official.nickname；会员形态=微信昵称）", example = "官方账号")
	public Object nickname;

	@Schema(description = "头像（官方形态=official.headerimgurl）", example = "")
	public Object headimgurl;

	@Schema(description = "用户名（仅会员形态；条件键）", example = "user1001")
	public Object username;

	@Schema(description = "会员头像（仅会员形态；条件键）")
	public Object avatar;

	@Schema(description = "会员 id（仅会员形态；条件键）", example = "1001")
	public Object user_id;

	@Schema(description = "手机号（仅会员形态且 source≠2；条件键）", example = "13800138000")
	public Object mobile;
}
