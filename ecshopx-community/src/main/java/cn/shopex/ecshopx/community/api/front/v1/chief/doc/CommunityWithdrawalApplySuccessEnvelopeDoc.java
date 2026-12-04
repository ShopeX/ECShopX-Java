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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长提现申请成功信封（标准 ApiResult；data=新提现单恒 16 键，复用 CommunityWithdrawalListRow，status=apply）。
 * 副作用（事务 READ_COMMITTED + **团长行 FOR UPDATE 锁**防并发透支）：INSERT 提现单（mobile 加密；wechat → pay_account=claims.open_id；alipay → 预设账号+姓名；bankcard → 预设卡号+银行名，account_name=claims.username）。
 */
@Schema(name = "CommunityWithdrawalApplySuccessEnvelope")
public class CommunityWithdrawalApplySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新提现单（恒 16 键；见 CommunityWithdrawalListRow）")
	public CommunityWithdrawalListRowDoc data;
}
