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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；扫条形码加入购物车请求体（2 键），对应
 * {@code OperatorCartController.scanCodeSales} 经 {@code CompanysAdminRequestMerge.mergeInputLikeFlexibleResolver}
 * 合并后读取的 distributor_id/barcode。query 与 JSON body 双通道，同名键 body 覆盖 query；
 * {@code @FlexibleBody(required=false)}：空体/非法 JSON/非对象根静默忽略，纯 query 亦可。
 * barcode 归一（normalizeOperatorScanBarcode）：null→"0"，Number→longValue 十进制串，其他→toString trim。
 */
@Schema(
		name = "CompanysOperatorScanAddCartBody",
		description = "扫码加购请求体（2 键；query 与 body 双通道等价合并，同名键 body 优先；body 可整体省略）")
public class CompanysOperatorScanAddCartBodyDoc {

	@Schema(description = "店铺 ID（弱类型 long，缺省 0=平台池/总部；条码解析与加购定位维度）", example = "0")
	public Long distributor_id;

	@Schema(
			description =
					"条形码（归一：null→\"0\"，Number→long 串，其他→trim）。按门店扩展码→门店主条码→平台池"
							+ "（distributor_id=0）回退解析 item_id；无匹配/空白报「商品找不到」，多匹配/非法 ID 报「商品数据异常」",
			example = "6901234567890")
	public String barcode;
}