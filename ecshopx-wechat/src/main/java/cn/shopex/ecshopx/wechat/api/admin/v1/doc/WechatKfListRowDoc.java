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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；客服列表行（微信 getkflist kf_list 元素**原样透传**，非固定契约；本代码已证键 kf_id）。
 * is_online：**条件键**——在线列表（getonlinekflist）成功且非空时按 kf_id 比对追加 Boolean；在线接口失败/空 → 不追加。
 * 其余键（如 kf_account/kf_nick/kf_headimgurl）由微信返回透传，本仓库代码未读取，样例仅含已证键。
 */
@Schema(name = "WechatKfListRow")
public class WechatKfListRowDoc {

	@Schema(description = "客服工号ID（微信返回，已证键；在线比对用）", example = "1001")
	public Object kf_id;

	@Schema(description = "是否在线（**条件键**：在线列表成功且非空才追加）", example = "true")
	public Boolean is_online;
}
