package com.example.cafeapp.data.model

import android.content.Context
import android.content.SharedPreferences

/**
 *  The object ActiveOrderManager is a singleton(one single instance/copy) that
 *  manages the active order id using shared preferences.
 *  This allows the app to remember the active order id even if you switch screen
 *  such as go to home page or close the app and reopens it .
 */
object ActiveOrderManager {
    /**
     *  The const val ActiveOrderFileName is the name of the
     *  shared preferences file where the active order id
     *  is stored on the device.
     */
    private const val ACTIVE_ORDER_FILE_NAME = "active_order"
    /**
     *  The const val ActiveOrderId is the key used to store the
     *  active order id in the shared preferences file.
     */
    private const val ACTIVE_ORDER_ID = "active_order_id"

    /**
     *  The  private helper function getPrefs returns a SharedPreferences instance.
     *  SharedPreferences is an API used for storing and retrieving data in a key value pair.
     *  It takes a Context object as an argument and returns a SharedPreferences object.
     *  The function here uses the filename constant and sets the mode to private which means that only the
     *  cafe app can access the file.
     */
    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(ACTIVE_ORDER_FILE_NAME, Context.MODE_PRIVATE)
    }

    /**
     * The saveActiveOrderId function saves the active order id to the shared preferences file.
     * the function is only used when a new order is created by the customer and becomes active.
     * */

    fun saveActiveOrderId(context: Context, orderId: String) {
        //This line here gets an editor to make changes to the shared preferences file.
        val editor = getPrefs(context).edit()
        //This line puts the orderId into the file using the defined key
        editor.putString(ACTIVE_ORDER_ID, orderId)
        //This line here apply the changes
        editor.apply()
    }

    /**
     *This function here retrieves the active order id from the shared preferences file.
     * */
    fun getActiveOrderId(context: Context): String? {
        //Read the string value associated with the key.
        return getPrefs(context).getString(ACTIVE_ORDER_ID, null)
    }

    /**
     * This function here clears the active order id from SharedPreferences file.
     * The function is only called when an order is completed.
     * */
    fun clearActiveOrderId(context: Context) {
        val editor = getPrefs(context).edit()
        //Removes the data associated with the key
        editor.remove(ACTIVE_ORDER_ID)
        editor.apply()
    }
}
