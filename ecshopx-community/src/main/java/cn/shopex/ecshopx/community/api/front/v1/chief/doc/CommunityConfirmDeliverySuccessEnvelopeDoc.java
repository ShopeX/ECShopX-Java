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
 * 仅 OpenAPI 文档；团长确认收货成功信封（标准 ApiResult；data=更新后重查主表行恒 17 键，复用 CommunityCreateActivityData，delivery_status=SUCCESS）。
 * 副作用：UPDATE delivery_status=SUCCESS + updated_at（**无事务注解，单条 UPDATE 原子**）。
 */
@Schema(name = "CommunityConfirmDeliverySuccessEnvelope")
public class CommunityConfirmDeliverySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后主表行（恒 17 键；delivery_status=SUCCESS）")
	public CommunityCreateActivityDataDoc data;
}
