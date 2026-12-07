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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 核销码成功响应（**裸 Map，无 ApiResult code/msg 包装**——
 * 控制器返回 ResponseEntity&lt;Map&gt;，front RightsController.getRightsCode）。
 * 证据：RightsFrontWxappGetRightsCodeService.getRightsCode —— 恒 4 键：
 * code=16 位随机数字；barcode_url/qrcode_url=data:image/jpg;base64 数据 URL（MemberBarcodeGenerateService）；
 * _ignore_data 恒 true。
 * 副作用（GET 有写）：Redis timescardcode:{code} → rights_id，TTL 60s；条码/二维码图片生成（内存）。
 */
@Schema(name = "OrdersFrontRightsCodeSuccess", description = "核销码成功响应（裸 4 键 Map，无 code/msg 信封）")
public class OrdersFrontRightsCodeSuccessDoc {

	@Schema(description = "条形码图片（data:image/jpg;base64 数据 URL）", example = "data:image/jpg;base64,/9j/4AAQSkZJRg==")
	public String barcode_url;

	@Schema(description = "二维码图片（data:image/jpg;base64 数据 URL）", example = "data:image/jpg;base64,/9j/4AAQSkZJRg==")
	public String qrcode_url;

	@Schema(description = "核销码（16 位随机数字；Redis TTL 60s）", example = "1234567890123456")
	public String code;

	@Schema(description = "恒 true（前端忽略 data 包装标记）", example = "true")
	public Boolean _ignore_data;
}