package foundation;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import util.CryptoTools;
import util.myTools;

public class VigenereCrypta {

	public static void main(String[] args) throws Exception
	{

		byte[] cipherText = CryptoTools.clean(CryptoTools.fileToBytes("data/diary.ct"));
        System.out.println("Cipher text:" + new String(cipherText));
		for(int k = 1; k < cipherText.length/2 && k < 50; k++)
		{
			double ic = CryptoTools.getIC(sample(cipherText, k));
			System.out.printf("Key length: %d IC: %f \n", k, ic);
		}
		
		//looks like key length is 9
		int keyLength = 9;
        //analyse(keyLength,cipherText);

//        for(int i = 1; i <=19; i++){
//            System.out.printf("Try key length: %d\n", i);
//            analyse(i,cipherText);
//        }

        guessDecrypt(cipherText);

	}

    public static void guessDecrypt(byte[] cipherText){

        Set<String> potentialKeys = new HashSet(Arrays.asList("diary", "labrys", "norvinsk", "update", "notes", "highlights", "encrypt", "agenda", "ruminates", "drafts", "unheard"));
        for(String key : potentialKeys)
        {
            key = key.toUpperCase().trim();
            byte[] decryptedText = decrypt(cipherText, key);
            System.out.printf("Key: %s | Decryption: %s\n", key, new String(decryptedText));
        }
    }

    public static void analyse(int keyLength, byte[] cipherText) throws Exception
    {
        double[] englishFrequencies = CryptoTools.ENGLISH;
        byte[] key = new byte[keyLength];
        byte[] workingCT = Arrays.copyOf(cipherText, cipherText.length);
        for(int i = 1 ; i <= keyLength; i++)
        {

            int maxDP = 0;
            byte probKey = 0;
            byte[] collected = sample(workingCT, keyLength);
            for(int j=0; j<26; j++)
            {
                byte[] decryptedText = CDecrypt.decrypt(collected, j);
                int[] decryptedFreq = CryptoTools.getFrequencies(decryptedText);
                //maximal dot product indicates closeness
                int dotProduct = myTools.dotProduct(englishFrequencies, decryptedFreq);
                if(dotProduct > maxDP)
                {
                    maxDP = dotProduct;
                    probKey = (byte)('A' + j);

                }

            }
            workingCT = Arrays.copyOfRange(workingCT, 1, workingCT.length-1);
            System.out.printf("Key position: %d is probably: %s\n" , i, (char) (probKey) );
            key[i-1] = probKey;
        }
        String bk = new String(decrypt(cipherText, new String(key)));
        System.out.printf("Decryption with key [%s]: %s\n", new String(key), bk);
    }
	/**
	 * Returns a sample of bytes a fixed length apart from the cipherText array
	 */
	public static byte[] sample(byte[] cipherText, int keyLength) throws Exception
	{
		ByteArrayOutputStream byteArrayStream = new ByteArrayOutputStream();
		
		for(int i = 0; i < cipherText.length; i = i + keyLength)
		{
			byteArrayStream.write(cipherText[i]);
		}
		byteArrayStream.close();
		return byteArrayStream.toByteArray();
	}
	/**
	 * alphabet only(26)
	 * @param cipherText
	 * @param key
	 * @return
	 */
	public static byte[] decrypt(byte[] cipherText, String key)
	{
		byte[] decryptedText = new byte[cipherText.length];
		byte[] byteKey = key.getBytes();
		int keyLength = byteKey.length;
		
		for(int i = 0 ; i < cipherText.length; i++)
		{
			int shiftKey = byteKey[i % keyLength] - 'A';
			
			int tmp = (cipherText[i] - 'A' - shiftKey) % 26;
						
			if(tmp <0)
				tmp += 26;
						
			decryptedText[i] = (byte) (tmp + 'A');
		}
		
		return decryptedText;
		
		
	}
	
	

	
	

}
